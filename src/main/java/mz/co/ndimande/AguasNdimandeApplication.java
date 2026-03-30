package mz.co.ndimande;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AguasNdimandeApplication {

    public static void main(String[] args) {
        SpringApplication.run(AguasNdimandeApplication.class, args);
    }
}
