package br.ufpi.multaja.notificacao.dto;

import br.ufpi.multaja.api.TipoInfracao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record NovaNotificacaoRequest(

        @NotNull(message = "informe a unidade")
        Long unidadeId,

        @NotNull(message = "informe o tipo de infração")
        TipoInfracao tipo,

        @NotBlank(message = "descreva o que aconteceu")
        @Size(max = 2000, message = "use no máximo 2000 caracteres")
        String descricao,

        @NotNull(message = "informe a data da ocorrência")
        LocalDate dataOcorrencia) {
}
