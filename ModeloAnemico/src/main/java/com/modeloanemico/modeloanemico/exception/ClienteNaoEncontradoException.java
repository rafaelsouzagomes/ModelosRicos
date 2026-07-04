package com.modeloanemico.modeloanemico.exception;

public class ClienteNaoEncontradoException extends RuntimeException {

    public ClienteNaoEncontradoException(Long id) {
        super("Cliente nao encontrado com id: " + id);
    }
}
