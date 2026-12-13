package br.ufpi.multaja.notificacao.dto;

import br.ufpi.multaja.api.StatusNotificacao;
import br.ufpi.multaja.api.TipoInfracao;

import java.time.LocalDate;

public record FiltroNotificacoes(
        StatusNotificacao status,
        TipoInfracao tipo,
        Long unidadeId,
        Long proprietarioId,
        LocalDate emitidaDe,
        LocalDate emitidaAte) {

    public static FiltroNotificacoes doProprietario(Long proprietarioId, StatusNotificacao status) {
        return new FiltroNotificacoes(status, null, null, proprietarioId, null, null);
    }
}
