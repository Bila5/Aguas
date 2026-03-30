package mz.co.ndimande.controller;

import lombok.RequiredArgsConstructor;
import mz.co.ndimande.service.ExtratoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.Map;

@Controller
@RequestMapping("/extrato")
@RequiredArgsConstructor
public class ExtratoController {

    private final ExtratoService service;

    @GetMapping
    public String extrato(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            Model model) {

        if (inicio == null) inicio = LocalDate.now().withDayOfMonth(1);
        if (fim    == null) fim    = LocalDate.now();

        Map<String, Object> resumo = service.resumo(inicio, fim);
        model.addAllAttributes(resumo);
        model.addAttribute("dataInicio", inicio);
        model.addAttribute("dataFim",    fim);
        return "extrato/index";
    }
}
