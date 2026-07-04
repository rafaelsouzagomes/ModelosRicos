package com.modeloanemico.modeloanemico.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.modeloanemico.modeloanemico.enums.StatusPedido;
import com.modeloanemico.modeloanemico.exception.ClienteNaoEncontradoException;
import com.modeloanemico.modeloanemico.exception.ItemPedidoNaoEncontradoException;
import com.modeloanemico.modeloanemico.exception.PedidoNaoEncontradoException;
import com.modeloanemico.modeloanemico.exception.ProdutoNaoEncontradoException;
import com.modeloanemico.modeloanemico.exception.RegraDeNegocioException;
import com.modeloanemico.modeloanemico.model.Cliente;
import com.modeloanemico.modeloanemico.model.ItemPedido;
import com.modeloanemico.modeloanemico.model.Pedido;
import com.modeloanemico.modeloanemico.model.Produto;
import com.modeloanemico.modeloanemico.repository.ClienteRepository;
import com.modeloanemico.modeloanemico.repository.PedidoRepository;
import com.modeloanemico.modeloanemico.repository.ProdutoRepository;

/**
 * Modelo Anemico: toda a regra de negocio do fluxo de pedido vive aqui.
 * As entidades (Pedido, ItemPedido) sao apenas sacos de dados com getters/setters.
 */
@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;

    public PedidoService(PedidoRepository pedidoRepository, ClienteRepository clienteRepository,
                          ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
    }

    @Transactional
    public Pedido abrirPedido(Long clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ClienteNaoEncontradoException(clienteId));

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setStatus(StatusPedido.ABERTO);
        pedido.setValorTotal(BigDecimal.ZERO);
        pedido.setItens(new ArrayList<>());
        pedido.setDataCriacao(LocalDateTime.now());

        return pedidoRepository.save(pedido);
    }

    @Transactional
    public Pedido adicionarItem(Long pedidoId, Long produtoId, Integer quantidade) {
        Pedido pedido = buscarPedidoOuFalhar(pedidoId);

        if (pedido.getStatus() != StatusPedido.ABERTO) {
            throw new RegraDeNegocioException("So e permitido adicionar itens a pedidos com status ABERTO");
        }

        if (quantidade == null || quantidade <= 0) {
            throw new RegraDeNegocioException("A quantidade deve ser maior que zero");
        }

        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(produtoId));

        ItemPedido item = new ItemPedido();
        item.setPedido(pedido);
        item.setProduto(produto);
        item.setQuantidade(quantidade);
        item.setPrecoUnitario(produto.getPrecoAtual());

        pedido.getItens().add(item);

        recalcularValorTotal(pedido);

        return pedido;
    }

    @Transactional
    public Pedido removerItem(Long pedidoId, Long itemId) {
        Pedido pedido = buscarPedidoOuFalhar(pedidoId);

        if (pedido.getStatus() != StatusPedido.ABERTO) {
            throw new RegraDeNegocioException("So e permitido remover itens de pedidos com status ABERTO");
        }

        ItemPedido item = pedido.getItens().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ItemPedidoNaoEncontradoException(itemId));

        pedido.getItens().remove(item);

        recalcularValorTotal(pedido);

        return pedido;
    }

    @Transactional
    public Pedido pagarPedido(Long pedidoId, BigDecimal valorPago) {
        Pedido pedido = buscarPedidoOuFalhar(pedidoId);

        if (pedido.getStatus() != StatusPedido.ABERTO) {
            throw new RegraDeNegocioException("Somente pedidos com status ABERTO podem ser pagos");
        }

        if (pedido.getItens().isEmpty()) {
            throw new RegraDeNegocioException("Um pedido sem itens nao pode ser pago");
        }

        if (valorPago == null || valorPago.compareTo(pedido.getValorTotal()) != 0) {
            throw new RegraDeNegocioException("O valor do pagamento deve ser exatamente igual ao valor total do pedido");
        }

        pedido.setStatus(StatusPedido.PAGO);

        return pedido;
    }

    @Transactional
    public Pedido enviarPedido(Long pedidoId) {
        Pedido pedido = buscarPedidoOuFalhar(pedidoId);

        if (pedido.getStatus() != StatusPedido.PAGO) {
            throw new RegraDeNegocioException("Um pedido so pode ser enviado se estiver com status PAGO");
        }

        pedido.setStatus(StatusPedido.ENVIADO);

        return pedido;
    }

    @Transactional
    public Pedido cancelarPedido(Long pedidoId) {
        Pedido pedido = buscarPedidoOuFalhar(pedidoId);

        if (pedido.getStatus() == StatusPedido.ENVIADO) {
            throw new RegraDeNegocioException("Um pedido ja enviado nao pode ser cancelado");
        }

        pedido.setStatus(StatusPedido.CANCELADO);

        return pedido;
    }

    @Transactional(readOnly = true)
    public Pedido buscarPorId(Long pedidoId) {
        return buscarPedidoOuFalhar(pedidoId);
    }

    private Pedido buscarPedidoOuFalhar(Long pedidoId) {
        return pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new PedidoNaoEncontradoException(pedidoId));
    }

    private void recalcularValorTotal(Pedido pedido) {
        BigDecimal total = pedido.getItens().stream()
                .map(item -> item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        pedido.setValorTotal(total);
    }
}
