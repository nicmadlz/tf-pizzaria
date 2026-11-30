package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.CancelarPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.IPedidoService;

@Component
public class CancelarPedidoUC {
    private final PedidosRepository pedidosRepository;
    private final IPedidoService pedidoService;

    @Autowired
    public CancelarPedidoUC(PedidosRepository pedidosRepository, IPedidoService pedidoService) {
        this.pedidosRepository = pedidosRepository;
        this.pedidoService = pedidoService;
    }


    public CancelarPedidoResponse run(long idPedido, String cpfCliente) {
        Pedido pedido = pedidosRepository.recuperaPedidosPorId(idPedido);
        // Pedido de outro cliente e tratado como inexistente (404): um cliente so enxerga os proprios pedidos
        if (pedido == null || !pedido.getCliente().getCpf().equals(cpfCliente)) {
            return null;
        }
        Pedido cancelado = pedidoService.cancela(pedido);
        return new CancelarPedidoResponse(cancelado.getId(), cancelado.getStatus());
    }
}
