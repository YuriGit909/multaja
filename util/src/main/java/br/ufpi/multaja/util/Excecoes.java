package br.ufpi.multaja.util;

import org.springframework.http.HttpStatus;

public final class Excecoes {
    private Excecoes() {
    }

    // 400 — dados de entrada inválidos
    public static class RequisicaoInvalida extends ApiException {
        public RequisicaoInvalida(String mensagem) {
            super(HttpStatus.BAD_REQUEST, mensagem);
        }
    }

    // 401 — credenciais inválidas
    public static class NaoAutorizado extends ApiException {
        public NaoAutorizado(String mensagem) {
            super(HttpStatus.UNAUTHORIZED, mensagem);
        }
    }

    // 403 — usuário autenticado, mas sem permissão (ex.: notificação de outra unidade)
    public static class AcessoNegado extends ApiException {
        public AcessoNegado(String mensagem) {
            super(HttpStatus.FORBIDDEN, mensagem);
        }
    }

    // 404 — recurso não existe
    public static class NaoEncontrado extends ApiException {
        public NaoEncontrado(String mensagem) {
            super(HttpStatus.NOT_FOUND, mensagem);
        }
    }

    // 409 — regra de negócio violada (ex.: prazo de 5 dias expirado, segunda contestação)
    public static class RegraNegocio extends ApiException {
        public RegraNegocio(String mensagem) {
            super(HttpStatus.CONFLICT, mensagem);
        }
    }
}
