package br.ufpi.multaja.util;

import org.springframework.http.HttpStatus;

public final class Excecoes {

    private Excecoes() {
    }

    public static class RequisicaoInvalida extends ApiException {
        public RequisicaoInvalida(String mensagem) {
            super(HttpStatus.BAD_REQUEST, mensagem);
        }
    }

    public static class NaoAutorizado extends ApiException {
        public NaoAutorizado(String mensagem) {
            super(HttpStatus.UNAUTHORIZED, mensagem);
        }
    }

    public static class AcessoNegado extends ApiException {
        public AcessoNegado(String mensagem) {
            super(HttpStatus.FORBIDDEN, mensagem);
        }
    }

    public static class NaoEncontrado extends ApiException {
        public NaoEncontrado(String mensagem) {
            super(HttpStatus.NOT_FOUND, mensagem);
        }
    }

    public static class RegraNegocio extends ApiException {
        public RegraNegocio(String mensagem) {
            super(HttpStatus.CONFLICT, mensagem);
        }
    }
}
