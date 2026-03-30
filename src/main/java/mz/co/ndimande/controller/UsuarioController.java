package mz.co.ndimande.controller;

import lombok.RequiredArgsConstructor;
import mz.co.ndimande.entity.Usuario;
import mz.co.ndimande.service.UsuarioService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService service;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", service.listarTodos());
        model.addAttribute("niveis",   Usuario.Nivel.values());
        return "usuarios/lista";
    }

    @PostMapping("/criar")
    public String criar(@RequestParam String nomeUsuario,
                        @RequestParam String senha,
                        @RequestParam Usuario.Nivel nivel,
                        RedirectAttributes ra) {
        try {
            service.criar(nomeUsuario, senha, nivel);
            ra.addFlashAttribute("sucesso", "Utilizador \"" + nomeUsuario + "\" criado com sucesso.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @GetMapping("/editar/{id}")
    public String editarForm(@PathVariable Long id, Model model) {
        model.addAttribute("usuario", service.buscarPorId(id));
        model.addAttribute("niveis",  Usuario.Nivel.values());
        return "usuarios/editar";
    }

    @PostMapping("/editar/{id}")
    public String editar(@PathVariable Long id,
                         @RequestParam String nomeUsuario,
                         @RequestParam Usuario.Nivel nivel,
                         @RequestParam(required = false) String novaSenha,
                         @AuthenticationPrincipal UserDetails principal,
                         RedirectAttributes ra) {
        try {
            Long idActual = service.listarTodos().stream()
                    .filter(u -> u.getNomeUsuario().equals(principal.getUsername()))
                    .findFirst().map(Usuario::getId).orElse(-1L);
            service.alterar(id, nomeUsuario, nivel, novaSenha, idActual);
            ra.addFlashAttribute("sucesso", "Utilizador actualizado com sucesso.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/toggle/{id}")
    public String toggle(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails principal,
                         RedirectAttributes ra) {
        try {
            Long idActual = service.listarTodos().stream()
                    .filter(u -> u.getNomeUsuario().equals(principal.getUsername()))
                    .findFirst().map(Usuario::getId).orElse(-1L);
            service.toggleAtivo(id, idActual);
            ra.addFlashAttribute("sucesso", "Estado do utilizador alterado.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id,
                           @AuthenticationPrincipal UserDetails principal,
                           RedirectAttributes ra) {
        try {
            Long idActual = service.listarTodos().stream()
                    .filter(u -> u.getNomeUsuario().equals(principal.getUsername()))
                    .findFirst().map(Usuario::getId).orElse(-1L);
            service.eliminar(id, idActual);
            ra.addFlashAttribute("sucesso", "Utilizador eliminado.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/usuarios";
    }
}
