package br.ufpi.multaja.contestacao.client;

import br.ufpi.multaja.api.AlterarStatusRequest;
import br.ufpi.multaja.api.NotificacaoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notificacao-service")
public interface NotificacaoClient {

    @GetMapping("/internal/notificacoes/{id}")
    NotificacaoDTO buscar(@PathVariable("id") Long id);

    @PutMapping("/internal/notificacoes/{id}/status")
    NotificacaoDTO alterarStatus(@PathVariable("id") Long id, @RequestBody AlterarStatusRequest corpo);
}