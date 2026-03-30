package mz.co.ndimande.controller;

import lombok.RequiredArgsConstructor;
import mz.co.ndimande.entity.Cliente;
import mz.co.ndimande.entity.Leitura;
import mz.co.ndimande.service.ClienteService;
import mz.co.ndimande.service.FacturaService;
import mz.co.ndimande.service.LeituraService;
import mz.co.ndimande.service.PagamentoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Optional;

@Controller
@RequestMapping("/leituras")
@RequiredArgsConstructor
public class LeituraController {

    private final ClienteService  clienteService;
    private final LeituraService  leituraService;
    private final FacturaService  facturaService;
    private final PagamentoService pagService;

    @GetMapping
    public String buscarCliente(@RequestParam(required = false) String codigo, Model model) {
        if (codigo != null && !codigo.isBlank()) {
            try {
                Cliente c = clienteService.buscarPorCodigo(codigo.trim().toUpperCase());
                model.addAttribute("cliente",         c);
                model.addAttribute("leituras",        leituraService.ultimasDuasLeituras(c));
                model.addAttribute("totalDivida",     facturaService.totalDividaCliente(c));
                model.addAttribute("ultimoPagamento", pagService.ultimoPagamento(c).orElse(null));

                // Leitura anterior para pré-preencher o form
                Optional<Leitura> ultima = leituraService.ultimaLeitura(c);
                model.addAttribute("leituraAnterior", ultima.map(Leitura::getLeituraAtual).orElse(0));
                model.addAttribute("primeiraLeitura", ultima.isEmpty());
            } catch (Exception e) {
                model.addAttribute("erro", e.getMessage());
            }
        }
        model.addAttribute("codigo", codigo);
        return "leituras/registar";
    }

    @PostMapping("/registar")
    public String registar(@RequestParam Long clienteId,
                           @RequestParam int leituraAnterior,
                           @RequestParam int leituraAtual,
                           RedirectAttributes ra) {
        try {
            Cliente c = clienteService.buscarPorId(clienteId);
            Leitura l = leituraService.registar(c, leituraAnterior, leituraAtual);
            ra.addFlashAttribute("sucesso",
                    "Leitura registada! Consumo: " + l.getConsumo() + " m³ | " +
                    "Factura gerada: " + String.format("%.2f", l.getValorConsumo()) + " MT");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/leituras";
    }
}
