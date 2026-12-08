package br.ufpi.multaja.notificacao;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

// Esqueleto que só sobe e responde /ping
@SpringBootApplication(scanBasePackages = "br.ufpi.multaja")
@EnableFeignClients
public class NotificacaoServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificacaoServiceApplication.class, args);
    }
}
