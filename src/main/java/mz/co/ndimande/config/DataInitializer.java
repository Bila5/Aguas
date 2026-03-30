package mz.co.ndimande.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mz.co.ndimande.service.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UsuarioService usuarioService;

    @Override
    public void run(String... args) {
        usuarioService.criarAdminInicial();
        log.info("==========================================================");
        log.info(" Águas Ndimande — Sistema iniciado");
        log.info(" Utilizador padrão: admin / admin123  (altere após 1º login)");
        log.info("==========================================================");
    }
}
