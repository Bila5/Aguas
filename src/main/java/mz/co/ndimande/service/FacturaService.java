package mz.co.ndimande.service;

import lombok.RequiredArgsConstructor;
import mz.co.ndimande.entity.Cliente;
import mz.co.ndimande.entity.Factura;
import mz.co.ndimande.entity.Leitura;
import mz.co.ndimande.repository.ClienteRepository;
import mz.co.ndimande.repository.FacturaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FacturaService {

    private static final BigDecimal TAXA_MULTA = new BigDecimal("0.20"); // 20%

    private final FacturaRepository  facturaRepo;
    private final ClienteRepository  clienteRepo;

    // ── Consultas ─────────────────────────────────────────────────────────────

    public Optional<Factura> buscarPorId(Long id) {
        return facturaRepo.findById(id);
    }

    public List<Factura> listarPorCliente(Cliente cliente) {
        return facturaRepo.findByClienteOrderByAnoReferenciaDescMesReferenciaDesc(cliente);
    }

    public List<Factura> facturasPendentes(Cliente cliente) {
        return facturaRepo.findByClienteAndPagoFalseOrderByMesReferenciaAsc(cliente);
    }

    public BigDecimal totalDividaCliente(Cliente cliente) {
        return facturaRepo.totalDividaPorCliente(cliente);
    }

    public BigDecimal totalDividaGlobal() {
        return facturaRepo.totalDividaGlobal();
    }

    // ── Geração de factura ────────────────────────────────────────────────────

    /**
     * Gera (ou devolve existente) a factura mensal de um cliente.
     *
     * Número da factura = "{mesReferencia}/{sequencialDoMes}"
     *   Ex.: Janeiro é o mês 1 → "1/1", "1/2", "1/3" ...
     *        Março  é o mês 3 → "3/1", "3/2" ...
     *
     * A multa é aplicada pelo scheduler do dia 11.
     * Aqui apenas calculamos: consumo + dívida anterior.
     */
    @Transactional
    public Factura gerarParaCliente(Cliente cliente, Leitura leitura, int mes, int ano) {

        // Evitar duplicado
        Optional<Factura> existente =
                facturaRepo.findByClienteAndMesReferenciaAndAnoReferencia(cliente, mes, ano);
        if (existente.isPresent()) {
            return existente.get();
        }

        // Dívida acumulada de facturas anteriores não pagas
        BigDecimal dividaAnterior = facturaRepo.totalDividaPorCliente(cliente);

        // Valor do consumo
        BigDecimal valorConsumo = (leitura != null) ? leitura.getValorConsumo() : BigDecimal.ZERO;

        // Total = consumo + dívida anterior (multa será adicionada no dia 11)
        BigDecimal total = valorConsumo.add(dividaAnterior).setScale(2, RoundingMode.HALF_UP);

        // Próximo sequencial do mês
        int seq = facturaRepo.maxSequencialDoMes(mes, ano) + 1;

        // Data de vencimento: dia 10 do mês seguinte
        LocalDate vencimento = LocalDate.of(ano, mes, 1).plusMonths(1).withDayOfMonth(10);

        Factura f = Factura.builder()
                .cliente(cliente)
                .leitura(leitura)
                .mesReferencia(mes)
                .anoReferencia(ano)
                .sequencialMes(seq)
                .valorConsumo(valorConsumo)
                .dividaAnterior(dividaAnterior)
                .multa(BigDecimal.ZERO)
                .valorTotal(total)
                .pago(false)
                .dataGeracao(LocalDate.now())
                .dataVencimento(vencimento)
                .build();

        return facturaRepo.save(f);
    }

    /**
     * Gera facturas para TODOS os clientes activos num determinado mês/ano.
     * Chamado pelo scheduler no início de cada mês.
     */
    @Transactional
    public void gerarParaTodosOsClientes(int mes, int ano) {
        List<Cliente> clientes = clienteRepo.findByAtivoTrueOrderByNomeAsc();
        for (Cliente c : clientes) {
            // Só gera se ainda não existir para este mês
            boolean jaExiste = facturaRepo
                    .findByClienteAndMesReferenciaAndAnoReferencia(c, mes, ano)
                    .isPresent();
            if (!jaExiste) {
                gerarParaCliente(c, null, mes, ano);
            }
        }
    }

    /**
     * Aplica multa de 20% em TODAS as facturas não pagas de meses anteriores.
     * Executado automaticamente todo dia 11.
     */
    @Transactional
    public int aplicarMultasAutomaticas() {
        LocalDate hoje = LocalDate.now();
        int mesActual  = hoje.getMonthValue();
        int anoActual  = hoje.getYear();

        List<Factura> pendentes = facturaRepo.findByPagoFalse();
        int contador = 0;

        for (Factura f : pendentes) {
            // Apenas facturas de meses anteriores (não o mês corrente)
            boolean mesAnterior = f.getAnoReferencia() < anoActual
                    || (f.getAnoReferencia().equals(anoActual) && f.getMesReferencia() < mesActual);

            if (mesAnterior) {
                BigDecimal multaActual  = f.getMulta();
                BigDecimal valorBase    = f.getValorConsumo().add(f.getDividaAnterior());
                // Multa acumula sobre o valor base (evita juros compostos na multa)
                BigDecimal novaMulta    = valorBase.multiply(TAXA_MULTA).setScale(2, RoundingMode.HALF_UP);

                if (novaMulta.compareTo(multaActual) > 0) { // Só actualiza se aumentou
                    f.setMulta(novaMulta);
                    f.setValorTotal(valorBase.add(novaMulta).setScale(2, RoundingMode.HALF_UP));
                    facturaRepo.save(f);
                    contador++;
                }
            }
        }
        return contador;
    }

    // ── Pagamento ─────────────────────────────────────────────────────────────

    /**
     * Aplica um pagamento distribuindo pelas facturas mais antigas primeiro.
     * Devolve o restante (troco) caso o valor pago exceda a dívida total.
     */
    @Transactional
    public BigDecimal aplicarPagamento(Cliente cliente, BigDecimal valorPago) {
        List<Factura> pendentes = facturaRepo
                .findByClienteAndPagoFalseOrderByMesReferenciaAsc(cliente);

        BigDecimal restante = valorPago;

        for (Factura f : pendentes) {
            if (restante.compareTo(BigDecimal.ZERO) <= 0) break;

            BigDecimal valorFactura = f.getValorTotal();

            if (restante.compareTo(valorFactura) >= 0) {
                // Quita totalmente
                f.setPago(true);
                f.setValorTotal(BigDecimal.ZERO);
                restante = restante.subtract(valorFactura);
            } else {
                // Pagamento parcial
                f.setValorTotal(valorFactura.subtract(restante).setScale(2, RoundingMode.HALF_UP));
                restante = BigDecimal.ZERO;
            }
            facturaRepo.save(f);
        }

        return restante; // troco (normalmente zero)
    }
}
