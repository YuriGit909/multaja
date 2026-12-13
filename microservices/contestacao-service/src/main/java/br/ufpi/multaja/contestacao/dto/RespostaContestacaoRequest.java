package br.ufpi.multaja.contestacao.dto;

import br.ufpi.multaja.api.StatusContestacao;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RespostaContestacaoRequest(
        @NotNull(message = "informe ACEITA ou REJEITADA")
        StatusContestacao decisao,

        @Size(max = 2000, message = "no máximo 2000 caracteres")
        String justificativa) { }
