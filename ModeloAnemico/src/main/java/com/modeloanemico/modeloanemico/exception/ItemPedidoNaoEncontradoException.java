package com.modeloanemico.modeloanemico.exception;

public class ItemPedidoNaoEncontradoException extends RuntimeException {

    public ItemPedidoNaoEncontradoException(Long id) {
        super("Item de pedido nao encontrado com id: " + id);
    }
}
