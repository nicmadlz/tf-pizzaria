package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses;

import java.util.List;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;

public record SubmeterPedidoResponse(Pedido pedido, List<Produto> itensIndisponiveis) {
    public boolean aprovado() {
        return itensIndisponiveis.isEmpty();
    }
}
