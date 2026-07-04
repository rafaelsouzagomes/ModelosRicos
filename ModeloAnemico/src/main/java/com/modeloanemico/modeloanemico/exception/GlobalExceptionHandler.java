package com.modeloanemico.modeloanemico.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({
            PedidoNaoEncontradoException.class,
            ClienteNaoEncontradoException.class,
            ProdutoNaoEncontradoException.class,
            ItemPedidoNaoEncontradoException.class
    })
    public ResponseEntity<ErrorResponse> tratarNaoEncontrado(RuntimeException ex) {
        return construirResposta(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<ErrorResponse> tratarRegraDeNegocio(RegraDeNegocioException ex) {
        return construirResposta(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
    }

    private ResponseEntity<ErrorResponse> construirResposta(HttpStatus status, String mensagem) {
        ErrorResponse erro = new ErrorResponse(LocalDateTime.now(), status.value(), status.getReasonPhrase(), mensagem);
        return ResponseEntity.status(status).body(erro);
    }
}
