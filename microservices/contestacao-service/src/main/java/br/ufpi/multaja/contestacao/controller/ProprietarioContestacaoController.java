package br.ufpi.multaja.contestacao.controller;

import br.ufpi.multaja.api.Headers;
import br.ufpi.multaja.api.StatusContestacao;
import br.ufpi.multaja.contestacao.dto.ContestacaoDTO;
import br.ufpi.multaja.contestacao.service.ContestacaoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/proprietario/contestacoes")
public class ProprietarioContestacaoController {

    private final ContestacaoService servico;

    public ProprietarioContestacaoController(ContestacaoService servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<ContestacaoDTO> minhas(@RequestParam(name = "status", required = false) StatusContestacao status,
                                       @RequestHeader(Headers.USUARIO_ID) Long usuarioId) {
        return servico.listarDoProprietario(usuarioId, status);
    }

    @GetMapping("/{id}")
    public ContestacaoDTO detalhar(@PathVariable("id") Long id,
                                   @RequestHeader(Headers.USUARIO_ID) Long usuarioId) {
        return servico.detalharDoProprietario(id, usuarioId);
    }
}