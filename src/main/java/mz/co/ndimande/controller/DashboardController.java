package mz.co.ndimande.controller;

import lombok.RequiredArgsConstructor;
import mz.co.ndimande.repository.ClienteRepository;
import mz.co.ndimande.repository.FacturaRepository;
import mz.co.ndimande.repository.PagamentoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final ClienteRepository   clienteRepo;
    private final FacturaRepository   facturaRepo;
    private final PagamentoRepository pagRepo;

    @GetMapping
    public String dashboard(Model model) {
        LocalDateTime inicioMes = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime agora     = LocalDateTime.now();

        model.addAttribute("totalClientes",   clienteRepo.findByAtivoTrueOrderByNomeAsc().size());
        model.addAttribute("totalDivida",     facturaRepo.totalDividaGlobal());
        model.addAttribute("recebidoMes",     pagRepo.totalRecebidoNoPeriodo(inicioMes, agora));
        model.addAttribute("facturasPendentes", facturaRepo.findByPagoFalse().size());
        return "dashboard";
    }
}
