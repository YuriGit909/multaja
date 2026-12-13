package br.ufpi.multaja.contestacao.controller;

import br.ufpi.multaja.api.Headers;
import br.ufpi.multaja.api.StatusContestacao;
import br.ufpi.multaja.contestacao.dto.ContestacaoDTO;
import br.ufpi.multaja.contestacao.dto.NovaContestacaoRequest;
import br.ufpi.multaja.contestacao.dto.RespostaContestacaoRequest;
import br.ufpi.multaja.contestacao.service.ContestacaoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/contestacoes")
public class ContestacaoController {

    private final ContestacaoService servico;
    public ContestacaoController(ContestacaoService servico) {
        this.servico = servico;
    }

    @PostMapping
    public ResponseEntity<ContestacaoDTO> contestar(@Valid @RequestBody NovaContestacaoRequest requisicao,
                                                    @RequestHeader(Headers.USUARIO_ID) Long usuarioId) {
        ContestacaoDTO criada = servico.contestar(requisicao, usuarioId);
        return ResponseEntity.created(URI.create("/contestacoes/" + criada.id())).body(criada);
    }

    @GetMapping
    public List<ContestacaoDTO> listar(@RequestParam(name = "notificacaoId", required = false) Long notificacaoId,
                                       @RequestParam(name = "status", required = false) StatusContestacao status,
                                       @RequestHeader(Headers.USUARIO_ID) Long usuarioId,
                                       @RequestHeader(Headers.PERFIL) String perfil) {
        return servico.listar(notificacaoId, status, usuarioId, perfil);
    }

    @GetMapping("/{id}")
    public ContestacaoDTO detalhar(@PathVariable("id") Long id,
                                   @RequestHeader(Headers.USUARIO_ID) Long usuarioId,
                                   @RequestHeader(Headers.PERFIL) String perfil) {
        return servico.detalhar(id, usuarioId, perfil);
    }

    @PutMapping("/{id}/resposta")
    public ContestacaoDTO responder(@PathVariable("id") Long id,
                                    @Valid @RequestBody RespostaContestacaoRequest requisicao,
                                    @RequestHeader(Headers.USUARIO_ID) Long adminId) {
        return servico.responder(id, requisicao, adminId);
    }
}