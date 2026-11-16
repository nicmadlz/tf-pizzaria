package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados;

import java.time.LocalDateTime;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

public interface PedidosRepository {
    Pedido salva(Pedido pedido);
    int contaPedidosDesde(String cpfCliente, LocalDateTime desde);
    Pedido recuperaPedidosPorId(long id);
}
