package br.ufpi.multaja.contestacao.dto;

import br.ufpi.multaja.api.StatusContestacao;
import java.time.LocalDateTime;

public record ContestacaoDTO(
        Long id,
        Long notificacaoId,
        Long proprietarioId,
        String texto,
        StatusContestacao status,
        LocalDateTime dataEnvio,
        String justificativa,
        LocalDateTime dataResposta) { }
