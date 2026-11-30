package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.StatusPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ConsultarStatusPedidoUC {
    private final PedidosRepository pedidosRepository;

    @Autowired
    public ConsultarStatusPedidoUC(PedidosRepository pedidosRepository) {
        this.pedidosRepository = pedidosRepository;
    }

    public StatusPedidoResponse run(long idPedido, String cpfCliente) {
        Pedido pedido = pedidosRepository.recuperaPedidosPorId(idPedido);
        // Pedido de outro cliente e tratado como inexistente (404): um cliente so enxerga os proprios pedidos
        if (pedido == null || !pedido.getCliente().getCpf().equals(cpfCliente)) {
            return null;
        }
        return new StatusPedidoResponse(pedido.getId(), pedido.getStatus(), pedido.getHistorico());
    }
}
