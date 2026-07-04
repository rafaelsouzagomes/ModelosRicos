package com.modeloanemico.modeloanemico.exception;

public class PedidoNaoEncontradoException extends RuntimeException {

    public PedidoNaoEncontradoException(Long id) {
        super("Pedido nao encontrado com id: " + id);
    }
}
