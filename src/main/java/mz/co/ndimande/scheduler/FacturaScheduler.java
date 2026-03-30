package mz.co.ndimande.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mz.co.ndimande.service.FacturaService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDate;

/**
 * Tarefas automáticas do sistema Águas Ndimande.
 *
 * ┌─────────────────────────────────────────────────────────────────────┐
 * │  Dia  1 de cada mês: Gerar facturas para todos os clientes activos  │
 * │  Dia 11 de cada mês: Aplicar multa de 20% nas facturas em atraso   │
 * └─────────────────────────────────────────────────────────────────────┘
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class FacturaScheduler {

    private final FacturaService facturaService;

    /**
     * Dia 1 de cada mês às 01:00 — gerar facturas para todos os clientes.
     * cron: segundo minuto hora dia mês dia-semana
     */
    @Scheduled(cron = "0 0 1 1 * *")
    public void gerarFacturasMensais() {
        LocalDate hoje = LocalDate.now();
        int mes = hoje.getMonthValue();
        int ano = hoje.getYear();
        log.info("[SCHEDULER] A gerar facturas mensais para {}/{} ...", mes, ano);
        try {
            facturaService.gerarParaTodosOsClientes(mes, ano);
            log.info("[SCHEDULER] Facturas do mês {}/{} geradas com sucesso.", mes, ano);
        } catch (Exception e) {
            log.error("[SCHEDULER] Erro ao gerar facturas mensais: {}", e.getMessage(), e);
        }
    }

    /**
     * Dia 11 de cada mês às 08:00 — aplicar multa de 20% em facturas em atraso.
     */
    @Scheduled(cron = "0 0 8 11 * *")
    public void aplicarMultasAutomaticas() {
        log.info("[SCHEDULER] A aplicar multas automáticas de 20% ...");
        try {
            int total = facturaService.aplicarMultasAutomaticas();
            log.info("[SCHEDULER] Multa aplicada a {} factura(s) em atraso.", total);
        } catch (Exception e) {
            log.error("[SCHEDULER] Erro ao aplicar multas: {}", e.getMessage(), e);
        }
    }
}
