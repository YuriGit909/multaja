package br.ufpi.multaja.notificacao.controller;

import br.ufpi.multaja.api.Headers;
import br.ufpi.multaja.api.NotificacaoDTO;
import br.ufpi.multaja.api.StatusNotificacao;
import br.ufpi.multaja.api.TipoInfracao;
import br.ufpi.multaja.notificacao.dto.FiltroNotificacoes;
import br.ufpi.multaja.notificacao.dto.NovaNotificacaoRequest;
import br.ufpi.multaja.notificacao.service.NotificacaoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/notificacoes")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    public NotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @PostMapping
    public ResponseEntity<NotificacaoDTO> registrar(@RequestHeader(Headers.USUARIO_ID) Long adminId,
                                                    @Valid @RequestBody NovaNotificacaoRequest requisicao) {
        NotificacaoDTO criada = notificacaoService.registrar(requisicao, adminId);
        return ResponseEntity.created(URI.create("/notificacoes/" + criada.id())).body(criada);
    }

    @GetMapping
    public List<NotificacaoDTO> listar(
            @RequestParam(name = "status", required = false) StatusNotificacao status,
            @RequestParam(name = "tipo", required = false) TipoInfracao tipo,
            @RequestParam(name = "unidadeId", required = false) Long unidadeId,
            @RequestParam(name = "proprietarioId", required = false) Long proprietarioId,
            @RequestParam(name = "emitidaDe", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate emitidaDe,
            @RequestParam(name = "emitidaAte", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate emitidaAte) {
        return notificacaoService.listar(
                new FiltroNotificacoes(status, tipo, unidadeId, proprietarioId, emitidaDe, emitidaAte));
    }

    @GetMapping("/{id}")
    public NotificacaoDTO detalhar(@PathVariable("id") Long id) {
        return notificacaoService.detalhar(id);
    }
}
