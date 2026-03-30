package mz.co.ndimande.service;

import lombok.RequiredArgsConstructor;
import mz.co.ndimande.entity.Cliente;
import mz.co.ndimande.repository.ClienteRepository;
import mz.co.ndimande.repository.FacturaRepository;
import mz.co.ndimande.repository.LeituraRepository;
import mz.co.ndimande.repository.PagamentoRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExtratoService {

    private final ClienteRepository  clienteRepo;
    private final FacturaRepository  facturaRepo;
    private final PagamentoRepository pagRepo;
    private final LeituraRepository  leituraRepo;

    /**
     * Resumo global para o extrato: totalRecebido, totalDívida, balanço,
     * lista de clientes com estado de cada um.
     */
    public Map<String, Object> resumo(LocalDate inicio, LocalDate fim) {
        LocalDateTime dtInicio = inicio.atStartOfDay();
        LocalDateTime dtFim    = fim.atTime(23, 59, 59);

        BigDecimal totalRecebido = pagRepo.totalRecebidoNoPeriodo(dtInicio, dtFim);
        BigDecimal totalDivida   = facturaRepo.totalDividaGlobal();
        BigDecimal balanco        = totalRecebido.subtract(totalDivida);

        var pagamentos = pagRepo.findPagamentosNoPeriodo(dtInicio, dtFim);
        var clientes   = clienteRepo.findByAtivoTrueOrderByNomeAsc();

        // Calcular, por cliente, quanto pagou no período e quanto deve agora
        Map<Long, BigDecimal> pagoPorCliente = pagamentos.stream().collect(
                Collectors.groupingBy(
                        p -> p.getCliente().getId(),
                        Collectors.reducing(BigDecimal.ZERO, p -> p.getValorPago(), BigDecimal::add)
                )
        );

        List<Map<String, Object>> estadoClientes = new ArrayList<>();
        int pagaram = 0, naoPagaram = 0;

        for (Cliente c : clientes) {
            BigDecimal pago   = pagoPorCliente.getOrDefault(c.getId(), BigDecimal.ZERO);
            BigDecimal divida = facturaRepo.totalDividaPorCliente(c);
            var ultLeituras   = leituraRepo.findUltimasDuasLeituras(c);
            var ultPag        = pagRepo.findUltimoPagamento(c);

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("cliente",     c);
            row.put("pagoPeriodo", pago);
            row.put("divida",      divida);
            row.put("leituras",    ultLeituras);
            row.put("ultimoPag",   ultPag.orElse(null));

            String estado;
            if (pago.compareTo(BigDecimal.ZERO) > 0 && divida.compareTo(BigDecimal.ZERO) == 0) {
                estado = "LIQUIDADO";
            } else if (pago.compareTo(BigDecimal.ZERO) > 0 && divida.compareTo(BigDecimal.ZERO) > 0) {
                estado = "PARCIAL";
            } else if (divida.compareTo(BigDecimal.ZERO) == 0) {
                estado = "SEM_DIVIDA";
            } else {
                estado = "POR_PAGAR";
            }
            row.put("estado", estado);

            if (pago.compareTo(BigDecimal.ZERO) > 0) pagaram++;
            else naoPagaram++;

            estadoClientes.add(row);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalRecebido",   totalRecebido);
        result.put("totalDivida",     totalDivida);
        result.put("balanco",         balanco);
        result.put("totalClientes",   clientes.size());
        result.put("pagaram",         pagaram);
        result.put("naoPagaram",      naoPagaram);
        result.put("pagamentos",      pagamentos);
        result.put("estadoClientes",  estadoClientes);
        return result;
    }
}
