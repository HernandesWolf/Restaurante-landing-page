package com.restaurante.service;

import com.restaurante.config.ApiException;
import com.restaurante.dto.Dtos.ItemPedidoRequest;
import com.restaurante.dto.Dtos.PedidoRequest;
import com.restaurante.dto.Dtos.PedidoResponse;
import com.restaurante.model.ItemPedido;
import com.restaurante.model.Pedido;
import com.restaurante.model.Produto;
import com.restaurante.repository.PedidoRepository;
import com.restaurante.repository.ProdutoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidos;
    private final ProdutoRepository produtos;

    public PedidoService(PedidoRepository pedidos, ProdutoRepository produtos) {
        this.pedidos = pedidos;
        this.produtos = produtos;
    }

    /**
     * Cria o pedido: valida produtos, confere estoque, dá baixa e calcula o total.
     * Tudo em UMA transação: se qualquer item falhar, nada é salvo e o estoque volta ao normal.
     */
    @Transactional
    public PedidoResponse criar(PedidoRequest req) {
        Pedido pedido = new Pedido(req.nomeCliente().trim(), req.telefone(), req.observacao());

        // Ordenar por id evita "deadlock" quando dois pedidos travam os mesmos produtos em ordens diferentes.
        List<ItemPedidoRequest> itens = req.itens().stream()
                .sorted(Comparator.comparing(ItemPedidoRequest::produtoId)).toList();

        for (ItemPedidoRequest item : itens) {
            Produto produto = produtos.buscarParaAtualizar(item.produtoId())
                    .filter(Produto::isAtivo)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                            "Produto não encontrado: " + item.produtoId()));

            if (produto.getEstoque() < item.quantidade()) {
                throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "Estoque insuficiente para " + produto.getNome()
                                + " (disponível: " + produto.getEstoque() + ")");
            }
            produto.baixarEstoque(item.quantidade());
            pedido.adicionarItem(new ItemPedido(pedido, produto, item.quantidade()));
        }
        return PedidoResponse.de(pedidos.save(pedido));
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscar(Long id) {
        return pedidos.findById(id).map(PedidoResponse::de)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Pedido não encontrado: " + id));
    }
}
