package com.restaurante.dto;

import com.restaurante.model.ItemPedido;
import com.restaurante.model.Pedido;
import com.restaurante.model.Produto;
import com.restaurante.model.Reserva;
import com.restaurante.model.StatusPedido;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Todos os "pacotinhos" de entrada/saída da API, juntos num arquivo só para facilitar a leitura. */
public final class Dtos {

    private Dtos() {
    }

    // ---------- Cardápio ----------
    public record ProdutoResponse(Long id, String nome, String descricao, BigDecimal preco,
                                  String categoria, String categoriaSlug, boolean disponivel) {
        public static ProdutoResponse de(Produto p) {
            return new ProdutoResponse(p.getId(), p.getNome(), p.getDescricao(), p.getPreco(),
                    p.getCategoria().getNome(), p.getCategoria().getSlug(), p.getEstoque() > 0);
        }
    }

    // ---------- Pedido ----------
    public record ItemPedidoRequest(
            @NotNull(message = "produtoId é obrigatório") Long produtoId,
            @Min(value = 1, message = "quantidade mínima é 1")
            @Max(value = 50, message = "quantidade máxima por item é 50") int quantidade) {
    }

    public record PedidoRequest(
            @NotBlank(message = "nomeCliente é obrigatório") @Size(max = 100) String nomeCliente,
            @Size(max = 20) String telefone,
            @Size(max = 300) String observacao,
            @NotEmpty(message = "o pedido precisa ter ao menos 1 item") @Valid List<ItemPedidoRequest> itens) {
    }

    public record ItemPedidoResponse(String produto, int quantidade, BigDecimal precoUnitario, BigDecimal subtotal) {
        public static ItemPedidoResponse de(ItemPedido i) {
            return new ItemPedidoResponse(i.getProduto().getNome(), i.getQuantidade(),
                    i.getPrecoUnitario(), i.getSubtotal());
        }
    }

    /** Não devolve telefone: GET /pedido/{id} é público e não deve vazar dados pessoais. */
    public record PedidoResponse(Long id, String nomeCliente, StatusPedido status, BigDecimal total,
                                 LocalDateTime criadoEm, List<ItemPedidoResponse> itens) {
        public static PedidoResponse de(Pedido p) {
            return new PedidoResponse(p.getId(), p.getNomeCliente(), p.getStatus(), p.getTotal(), p.getCriadoEm(),
                    p.getItens().stream().map(ItemPedidoResponse::de).toList());
        }
    }

    // ---------- Reserva ----------
    public record ReservaRequest(
            @NotBlank(message = "nomeCliente é obrigatório") @Size(max = 100) String nomeCliente,
            @NotBlank(message = "telefone é obrigatório") @Size(max = 20) String telefone,
            @NotNull(message = "dataHora é obrigatória") @Future(message = "a reserva precisa ser para o futuro") LocalDateTime dataHora,
            @Min(value = 1, message = "mínimo de 1 pessoa") @Max(value = 20, message = "máximo de 20 pessoas") int quantidadePessoas) {
    }

    public record ReservaResponse(Long id, String nomeCliente, String telefone,
                                  LocalDateTime dataHora, int quantidadePessoas) {
        public static ReservaResponse de(Reserva r) {
            return new ReservaResponse(r.getId(), r.getNomeCliente(), r.getTelefone(),
                    r.getDataHora(), r.getQuantidadePessoas());
        }
    }

    // ---------- Login ----------
    public record LoginRequest(@NotBlank String username, @NotBlank String senha) {
    }

    public record LoginResponse(String token, String tipo, long expiraEmSegundos) {
    }

    // ---------- Relatório ----------
    public record FaturamentoResponse(LocalDate data, long quantidadePedidos, BigDecimal faturamentoTotal) {
    }
}
