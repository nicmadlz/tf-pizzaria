package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.PagarPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.ICozinhaService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.IPagamentoService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.IPedidoService;

@Component
public class PagarPedidoUC {
    private final PedidosRepository pedidosRepository;
    private final IPedidoService pedidoService;
    private final IPagamentoService pagamentoService;
    private final ICozinhaService cozinhaService;

    @Autowired
    public PagarPedidoUC(PedidosRepository pedidosRepository, IPedidoService pedidoService,
                         IPagamentoService pagamentoService, ICozinhaService cozinhaService) {
        this.pedidosRepository = pedidosRepository;
        this.pedidoService = pedidoService;
        this.pagamentoService = pagamentoService;
        this.cozinhaService = cozinhaService;
    }

    // Devolve null se o pedido nao existe; lanca IllegalStateException se o pedido nao pode ser pago
    public PagarPedidoResponse run(long idPedido, String cpfCliente) {
        Pedido pedido = pedidosRepository.recuperaPedidosPorId(idPedido);
        // Pedido de outro cliente e tratado como inexistente (404): um cliente so enxerga os proprios pedidos
        if (pedido == null || !pedido.getCliente().getCpf().equals(cpfCliente)) {
            return null;
        }
        pedidoService.validaPagamento(pedido);  // antes de cobrar: so APROVADO
        if (!pagamentoService.efetuaPagamento(pedido)) {
            throw new IllegalStateException("Pagamento recusado para o pedido " + idPedido);
        }
        Pedido pago = pedidoService.registraPagamento(pedido);
        cozinhaService.chegadaDePedido(pago);  // a partir daqui a cozinha e a entrega seguem sozinhas
        return new PagarPedidoResponse(pago.getId(), pago.getStatus(), pago.getDataHoraPagamento());
    }
}
