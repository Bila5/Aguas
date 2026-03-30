package mz.co.ndimande.service;

import lombok.RequiredArgsConstructor;
import mz.co.ndimande.entity.Cliente;
import mz.co.ndimande.entity.Pagamento;
import mz.co.ndimande.repository.PagamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PagamentoService {

    private final PagamentoRepository pagRepo;
    private final FacturaService       facturaService;

    public Optional<Pagamento> ultimoPagamento(Cliente cliente) {
        return pagRepo.findUltimoPagamento(cliente);
    }

    public List<Pagamento> historico(Cliente cliente) {
        return pagRepo.findByClienteOrderByDataPagamentoDesc(cliente);
    }

    public BigDecimal totalRecebidoNoPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return pagRepo.totalRecebidoNoPeriodo(inicio, fim);
    }

    public List<Pagamento> pagamentosNoPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return pagRepo.findPagamentosNoPeriodo(inicio, fim);
    }

    /**
     * Regista pagamento, distribui pelas facturas mais antigas e guarda o registo.
     */
    @Transactional
    public Pagamento registar(Cliente cliente, BigDecimal valorPago, String observacao) {
        BigDecimal divida = facturaService.totalDividaCliente(cliente);

        if (valorPago.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("O valor de pagamento deve ser superior a zero.");
        }
        if (valorPago.compareTo(divida) > 0) {
            throw new RuntimeException("O valor não pode ser superior à dívida total ("
                    + String.format("%.2f", divida) + " MT).");
        }

        // Distribuir pelas facturas
        facturaService.aplicarPagamento(cliente, valorPago);

        // Guardar registo do pagamento
        Pagamento p = Pagamento.builder()
                .cliente(cliente)
                .valorPago(valorPago)
                .observacao(observacao)
                .build();
        return pagRepo.save(p);
    }
}
