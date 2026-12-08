package br.ufpi.multaja.api;

// Formato único de erro de todos os serviços. Ex.: {"status":404,"erro":"Notificação não encontrada"}
public record ErroDTO(int status, String erro) {
}
