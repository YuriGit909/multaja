package br.ufpi.multaja.notificacao.controller;

import br.ufpi.multaja.api.Headers;
import br.ufpi.multaja.api.NotificacaoDTO;
import br.ufpi.multaja.api.StatusNotificacao;
import br.ufpi.multaja.notificacao.service.NotificacaoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/proprietario/notificacoes")
public class ProprietarioNotificacaoController {

    private final NotificacaoService notificacaoService;

    public ProprietarioNotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @GetMapping
    public List<NotificacaoDTO> minhas(@RequestHeader(Headers.USUARIO_ID) Long usuarioId,
                                       @RequestParam(name = "status", required = false) StatusNotificacao status) {
        return notificacaoService.listarDoProprietario(usuarioId, status);
    }

    @GetMapping("/{id}")
    public NotificacaoDTO detalhar(@RequestHeader(Headers.USUARIO_ID) Long usuarioId,
                                   @PathVariable("id") Long id) {
        return notificacaoService.detalharDoProprietario(id, usuarioId);
    }
}
