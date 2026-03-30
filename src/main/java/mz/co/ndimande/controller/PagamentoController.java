package mz.co.ndimande.controller;

import lombok.RequiredArgsConstructor;
import mz.co.ndimande.entity.Cliente;
import mz.co.ndimande.service.ClienteService;
import mz.co.ndimande.service.FacturaService;
import mz.co.ndimande.service.PagamentoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;

@Controller
@RequestMapping("/pagamentos")
@RequiredArgsConstructor
public class PagamentoController {

    private final ClienteService  clienteService;
    private final PagamentoService pagService;
    private final FacturaService  facturaService;

    @GetMapping
    public String buscarCliente(@RequestParam(required = false) String codigo, Model model) {
        if (codigo != null && !codigo.isBlank()) {
            try {
                Cliente c = clienteService.buscarPorCodigo(codigo.trim().toUpperCase());
                model.addAttribute("cliente",          c);
                model.addAttribute("facturasPendentes", facturaService.facturasPendentes(c));
                model.addAttribute("totalDivida",      facturaService.totalDividaCliente(c));
            } catch (Exception e) {
                model.addAttribute("erro", e.getMessage());
            }
        }
        model.addAttribute("codigo", codigo);
        return "pagamentos/registar";
    }

    @PostMapping("/registar")
    public String registar(@RequestParam Long clienteId,
                           @RequestParam BigDecimal valorPago,
                           @RequestParam(required = false) String observacao,
                           RedirectAttributes ra) {
        try {
            Cliente c = clienteService.buscarPorId(clienteId);
            pagService.registar(c, valorPago, observacao);
            BigDecimal divida = facturaService.totalDividaCliente(c);
            ra.addFlashAttribute("sucesso",
                    "Pagamento de " + String.format("%.2f", valorPago) + " MT registado. " +
                    (divida.compareTo(BigDecimal.ZERO) == 0 ? "Conta liquidada! ✅" :
                     "Dívida restante: " + String.format("%.2f", divida) + " MT"));
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/pagamentos";
    }
}
