package com.modeloanemico.modeloanemico.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.modeloanemico.modeloanemico.enums.StatusPedido;

public record PedidoResponse(
        Long id,
        Long clienteId,
        StatusPedido status,
        BigDecimal valorTotal,
        LocalDateTime dataCriacao,
        List<ItemPedidoResponse> itens) {
}
