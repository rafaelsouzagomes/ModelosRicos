package com.modeloanemico.modeloanemico.exception;

public class ProdutoNaoEncontradoException extends RuntimeException {

    public ProdutoNaoEncontradoException(Long id) {
        super("Produto nao encontrado com id: " + id);
    }
}
