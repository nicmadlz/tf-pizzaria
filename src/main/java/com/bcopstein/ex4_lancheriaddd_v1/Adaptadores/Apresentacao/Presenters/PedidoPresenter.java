package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters;

import java.util.List;

public record PedidoPresenter(Long id, String status, String cpfCliente, String enderecoEntrega,
                              List<Item> itens, double valor, double impostos, double desconto,
                              double valorCobrado, List<ItemIndisponivel> itensIndisponiveis) {
    public record Item(long produtoId, String descricao, int quantidade, int precoUnitario) {}
    public record ItemIndisponivel(long produtoId, String descricao) {}
}
