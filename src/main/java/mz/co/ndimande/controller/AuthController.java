package mz.co.ndimande.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String loginPage(
            @RequestParam(value = "erro",  required = false) String erro,
            @RequestParam(value = "saiu",  required = false) String saiu,
            Model model) {

        if (erro != null)  model.addAttribute("erro",  "Utilizador ou senha incorrectos.");
        if (saiu != null)  model.addAttribute("info",  "Sessão encerrada com sucesso.");
        return "auth/login";
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }
}
