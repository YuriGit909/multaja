package br.ufpi.multaja.contestacao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NovaContestacaoRequest(
        @NotNull(message = "informe a notificação")
        Long notificacaoId,

        @NotBlank(message = "escreva o texto da contestação")
        @Size(max = 2000, message = "no máximo 2000 caracteres")
        String texto) { }
