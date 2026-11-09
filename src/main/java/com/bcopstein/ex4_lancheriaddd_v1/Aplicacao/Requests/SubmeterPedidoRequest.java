package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests;

import java.util.List;

public record SubmeterPedidoRequest(String cpf, String enderecoEntrega, List<Item> itens) {
    public record Item(long produtoId, int quantidade) {}
}
