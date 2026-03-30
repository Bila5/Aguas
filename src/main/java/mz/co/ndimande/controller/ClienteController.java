package mz.co.ndimande.controller;

import lombok.RequiredArgsConstructor;
import mz.co.ndimande.entity.Cliente;
import mz.co.ndimande.service.ClienteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Collections;

@Controller
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService service;

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        if (q != null && !q.isBlank()) {
            model.addAttribute("clientes", service.buscar(q.trim()));
            model.addAttribute("pesquisa", q);
        } else {
            model.addAttribute("clientes", service.listarActivos());
        }
        return "clientes/lista";
    }

    @GetMapping("/novo")
    public String novoForm() {
        return "clientes/form";
    }

    @PostMapping("/novo")
    public String novo(@RequestParam String nome,
                       @RequestParam(required = false) String contacto,
                       @RequestParam String codigoCliente,
                       @RequestParam(required = false) String documento,
                       RedirectAttributes ra) {
        try {
            service.cadastrar(nome, contacto, codigoCliente, documento);
            ra.addFlashAttribute("sucesso", "Cliente \"" + nome + "\" cadastrado com sucesso.");
            return "redirect:/clientes";
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
            return "redirect:/clientes/novo";
        }
    }

    @GetMapping("/editar/{id}")
    public String editarForm(@PathVariable Long id, Model model) {
        model.addAttribute("cliente", service.buscarPorId(id));
        return "clientes/editar";
    }

    @PostMapping("/editar/{id}")
    public String editar(@PathVariable Long id,
                         @RequestParam String nome,
                         @RequestParam(required = false) String contacto,
                         @RequestParam(required = false) String documento,
                         RedirectAttributes ra) {
        try {
            service.actualizar(id, nome, contacto, documento);
            ra.addFlashAttribute("sucesso", "Dados do cliente actualizados.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/clientes";
    }

    @PostMapping("/toggle/{id}")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        service.toggleActivo(id);
        ra.addFlashAttribute("sucesso", "Estado do cliente alterado.");
        return "redirect:/clientes";
    }
}
