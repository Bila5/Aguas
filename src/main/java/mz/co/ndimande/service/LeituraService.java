package mz.co.ndimande.service;

import lombok.RequiredArgsConstructor;
import mz.co.ndimande.entity.Cliente;
import mz.co.ndimande.entity.Factura;
import mz.co.ndimande.entity.Leitura;
import mz.co.ndimande.repository.LeituraRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LeituraService {

    private static final BigDecimal TARIFA_MINIMA    = new BigDecimal("300.00");
    private static final int        MINIMO_M3        = 6;
    private static final BigDecimal PRECO_M3_EXTRA   = new BigDecimal("50.00");

    private final LeituraRepository leituraRepo;
    private final FacturaService    facturaService;

    public List<Leitura> ultimasDuasLeituras(Cliente cliente) {
        return leituraRepo.findUltimasDuasLeituras(cliente);
    }

    public Optional<Leitura> ultimaLeitura(Cliente cliente) {
        return leituraRepo.findUltimaLeitura(cliente);
    }

    /**
     * Calcula o valor do consumo conforme a tarifa:
     *  - Até 6 m³ → 300 MT (mínimo)
     *  - Acima de 6 m³ → 300 + (consumo - 6) * 50 MT
     */
    public BigDecimal calcularValorConsumo(int consumo) {
        if (consumo <= MINIMO_M3) {
            return TARIFA_MINIMA;
        }
        return TARIFA_MINIMA.add(
                BigDecimal.valueOf(consumo - MINIMO_M3).multiply(PRECO_M3_EXTRA)
        );
    }

    /**
     * Registar leitura e gerar factura automaticamente.
     */
    @Transactional
    public Leitura registar(Cliente cliente, int leituraAnterior, int leituraAtual) {
        if (leituraAtual < leituraAnterior) {
            throw new RuntimeException("A leitura actual não pode ser menor que a anterior.");
        }

        LocalDate hoje = LocalDate.now();
        int mes = hoje.getMonthValue();
        int ano = hoje.getYear();

        if (leituraRepo.existsByClienteAndMesReferenciaAndAnoReferencia(cliente, mes, ano)) {
            throw new RuntimeException("Já existe uma leitura registada para este cliente em "
                    + hoje.getMonth().getDisplayName(java.time.format.TextStyle.FULL,
                      new java.util.Locale("pt", "PT")) + "/" + ano + ".");
        }

        int consumo = leituraAtual - leituraAnterior;
        BigDecimal valorConsumo = calcularValorConsumo(consumo);

        Leitura leitura = Leitura.builder()
                .cliente(cliente)
                .dataLeitura(hoje)
                .leituraAnterior(leituraAnterior)
                .leituraAtual(leituraAtual)
                .consumo(consumo)
                .valorConsumo(valorConsumo)
                .mesReferencia(mes)
                .anoReferencia(ano)
                .build();

        leitura = leituraRepo.save(leitura);

        // Gerar factura automaticamente após registar leitura
        facturaService.gerarParaCliente(cliente, leitura, mes, ano);

        return leitura;
    }
}
