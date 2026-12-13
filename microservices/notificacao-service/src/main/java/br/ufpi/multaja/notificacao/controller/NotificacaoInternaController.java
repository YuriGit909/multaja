package br.ufpi.multaja.notificacao.controller;

import br.ufpi.multaja.api.AlterarStatusRequest;
import br.ufpi.multaja.api.NotificacaoDTO;
import br.ufpi.multaja.notificacao.service.NotificacaoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/notificacoes")
public class NotificacaoInternaController {

    private final NotificacaoService notificacaoService;

    public NotificacaoInternaController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @GetMapping("/{id}")
    public NotificacaoDTO buscar(@PathVariable("id") Long id) {
        return notificacaoService.buscarInterna(id);
    }

    @PutMapping("/{id}/status")
    public NotificacaoDTO alterarStatus(@PathVariable("id") Long id, @RequestBody AlterarStatusRequest requisicao) {
        return notificacaoService.alterarStatus(id, requisicao);
    }
}
