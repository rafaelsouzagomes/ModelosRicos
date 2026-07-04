package com.modeloanemico.modeloanemico.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.modeloanemico.modeloanemico.dto.AbrirPedidoRequest;
import com.modeloanemico.modeloanemico.dto.AdicionarItemRequest;
import com.modeloanemico.modeloanemico.dto.PagamentoRequest;
import com.modeloanemico.modeloanemico.dto.PedidoResponse;
import com.modeloanemico.modeloanemico.mapper.PedidoMapper;
import com.modeloanemico.modeloanemico.model.Pedido;
import com.modeloanemico.modeloanemico.service.PedidoService;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> abrirPedido(@RequestBody AbrirPedidoRequest request) {
        Pedido pedido = pedidoService.abrirPedido(request.clienteId());
        return ResponseEntity.status(HttpStatus.CREATED).body(PedidoMapper.toResponse(pedido));
    }

    @GetMapping("/{pedidoId}")
    public ResponseEntity<PedidoResponse> buscarPedido(@PathVariable Long pedidoId) {
        Pedido pedido = pedidoService.buscarPorId(pedidoId);
        return ResponseEntity.ok(PedidoMapper.toResponse(pedido));
    }

    @PostMapping("/{pedidoId}/itens")
    public ResponseEntity<PedidoResponse> adicionarItem(@PathVariable Long pedidoId,
                                                          @RequestBody AdicionarItemRequest request) {
        Pedido pedido = pedidoService.adicionarItem(pedidoId, request.produtoId(), request.quantidade());
        return ResponseEntity.ok(PedidoMapper.toResponse(pedido));
    }

    @DeleteMapping("/{pedidoId}/itens/{itemId}")
    public ResponseEntity<PedidoResponse> removerItem(@PathVariable Long pedidoId, @PathVariable Long itemId) {
        Pedido pedido = pedidoService.removerItem(pedidoId, itemId);
        return ResponseEntity.ok(PedidoMapper.toResponse(pedido));
    }

    @PostMapping("/{pedidoId}/pagamento")
    public ResponseEntity<PedidoResponse> pagarPedido(@PathVariable Long pedidoId,
                                                        @RequestBody PagamentoRequest request) {
        Pedido pedido = pedidoService.pagarPedido(pedidoId, request.valorPago());
        return ResponseEntity.ok(PedidoMapper.toResponse(pedido));
    }

    @PostMapping("/{pedidoId}/enviar")
    public ResponseEntity<PedidoResponse> enviarPedido(@PathVariable Long pedidoId) {
        Pedido pedido = pedidoService.enviarPedido(pedidoId);
        return ResponseEntity.ok(PedidoMapper.toResponse(pedido));
    }

    @PostMapping("/{pedidoId}/cancelar")
    public ResponseEntity<PedidoResponse> cancelarPedido(@PathVariable Long pedidoId) {
        Pedido pedido = pedidoService.cancelarPedido(pedidoId);
        return ResponseEntity.ok(PedidoMapper.toResponse(pedido));
    }
}
