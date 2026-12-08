package br.ufpi.multaja.notificacao.controller;

import br.ufpi.multaja.api.Headers;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

// Só para teste de integração (Gateway -> serviço com os headers do usuário)
@RestController
public class PingController {
    @GetMapping({"/notificacoes/ping", "/proprietario/notificacoes/ping"})
    public Map<String, String> ping(
            @RequestHeader(value = Headers.USUARIO_ID, required = false) String usuarioId,
            @RequestHeader(value = Headers.PERFIL, required = false) String perfil) {
        return Map.of(
                "servico", "notificacao-service",
                "usuarioId", String.valueOf(usuarioId),
                "perfil", String.valueOf(perfil));
    }
}
