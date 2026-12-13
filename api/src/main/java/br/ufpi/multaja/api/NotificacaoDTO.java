package br.ufpi.multaja.api;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record NotificacaoDTO(
        Long id,
        Long unidadeId,
        String unidadeIdentificacao,
        Long proprietarioId,
        TipoInfracao tipo,
        String descricao,
        LocalDate dataOcorrencia,
        LocalDateTime dataEmissao,
        LocalDate prazoContestacao,
        StatusNotificacao status,
        boolean podeSerContestada) {
}
