package br.ufpi.multaja.contestacao.controller;

import br.ufpi.multaja.api.ErroDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ErrosContestacaoHandler {

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroDTO> tipoInvalido(MethodArgumentTypeMismatchException e) {
        return resposta(HttpStatus.BAD_REQUEST, e.getName() + ": valor inválido '" + e.getValue() + "'");
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ErroDTO> semHeader(MissingRequestHeaderException e) {
        return resposta(HttpStatus.BAD_REQUEST,
                "Header " + e.getHeaderName() + " ausente: a requisição precisa passar pelo Gateway");
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ErroDTO> conflito(ObjectOptimisticLockingFailureException e) {
        return resposta(HttpStatus.CONFLICT, "A contestação foi alterada ao mesmo tempo por outra operação. Tente de novo");
    }

    private ResponseEntity<ErroDTO> resposta(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(new ErroDTO(status.value(), mensagem));
    }
}