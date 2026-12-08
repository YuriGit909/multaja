package br.ufpi.multaja.api;

public record LoginResponse(String token, Long usuarioId, String nome, Perfil perfil) {
}
