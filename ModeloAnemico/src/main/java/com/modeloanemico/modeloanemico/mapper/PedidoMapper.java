package com.modeloanemico.modeloanemico.mapper;

import java.math.BigDecimal;
import java.util.List;

import com.modeloanemico.modeloanemico.dto.ItemPedidoResponse;
import com.modeloanemico.modeloanemico.dto.PedidoResponse;
import com.modeloanemico.modeloanemico.model.ItemPedido;
import com.modeloanemico.modeloanemico.model.Pedido;

public class PedidoMapper {

    private PedidoMapper() {
    }

    public static PedidoResponse toResponse(Pedido pedido) {
        List<ItemPedidoResponse> itens = pedido.getItens().stream()
                .map(PedidoMapper::toItemResponse)
                .toList();

        return new PedidoResponse(
                pedido.getId(),
                pedido.getCliente().getId(),
                pedido.getStatus(),
                pedido.getValorTotal(),
                pedido.getDataCriacao(),
                itens);
    }

    private static ItemPedidoResponse toItemResponse(ItemPedido item) {
        BigDecimal subtotal = item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade()));

        return new ItemPedidoResponse(
                item.getId(),
                item.getProduto().getId(),
                item.getProduto().getNome(),
                item.getQuantidade(),
                item.getPrecoUnitario(),
                subtotal);
    }
}
