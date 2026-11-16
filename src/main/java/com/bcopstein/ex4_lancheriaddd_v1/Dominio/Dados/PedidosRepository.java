package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados;

import java.time.LocalDateTime;
import java.util.List;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

public interface PedidosRepository {
    Pedido salva(Pedido pedido);
    int contaPedidosDesde(String cpfCliente, LocalDateTime desde);
    List<Pedido> listaEntregues(String cpfCliente, LocalDateTime de, LocalDateTime ate);
}
