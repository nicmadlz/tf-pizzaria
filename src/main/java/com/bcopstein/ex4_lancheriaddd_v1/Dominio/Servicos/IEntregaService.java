package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

public interface IEntregaService {
    // Recebe um pedido PRONTO da cozinha e o coloca na fila de entregas
    void chegadaDePedido(Pedido p);
}
