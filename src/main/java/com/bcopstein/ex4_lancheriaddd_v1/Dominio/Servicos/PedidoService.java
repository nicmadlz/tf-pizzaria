package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.RegistroStatus;

@Service
public class PedidoService implements IPedidoService {
    public static final int JANELA_FIDELIDADE_DIAS = 20;

    private final PedidosRepository pedidosRepository;
    private final IDescontoService descontoService;
    private final IImpostoService impostoService;
    private final Clock clock;

    @Autowired
    public PedidoService(PedidosRepository pedidosRepository, IDescontoService descontoService,
                         IImpostoService impostoService) {
        this(pedidosRepository, descontoService, impostoService, Clock.systemDefaultZone());
    }

    PedidoService(PedidosRepository pedidosRepository, IDescontoService descontoService,
                  IImpostoService impostoService, Clock clock) {
        this.pedidosRepository = pedidosRepository;
        this.descontoService = descontoService;
        this.impostoService = impostoService;
        this.clock = clock;
    }

    @Override
    public Pedido criaPedidoNovo(Cliente cliente, String enderecoEntrega, List<ItemPedido> itens) {
        if (cliente == null)
            throw new IllegalArgumentException("Cliente invalido");
        if (enderecoEntrega == null || enderecoEntrega.isBlank())
            throw new IllegalArgumentException("Endereco de entrega invalido");
        if (itens == null || itens.isEmpty())
            throw new IllegalArgumentException("Pedido sem itens");
        for (ItemPedido item : itens) {
            if (item.getQuantidade() <= 0)
                throw new IllegalArgumentException("Quantidade invalida para o produto " + item.getItem().getId());
        }
        return new Pedido(0, cliente, enderecoEntrega, LocalDateTime.now(clock), null, itens,
            Pedido.Status.NOVO, 0, 0, 0, 0);
    }

    // Custo final = itens - desconto + imposto (o imposto incide sobre o somatorio dos itens).
    @Override
    public Pedido aprova(Pedido novo) {
        double valor = novo.getItens().stream()
            .mapToDouble(item -> (double) item.getItem().getPreco() * item.getQuantidade())
            .sum();
        int pedidosRecentes = pedidosRepository.contaPedidosDesde(
            novo.getCliente().getCpf(), novo.getDataHoraSubmissao().minusDays(JANELA_FIDELIDADE_DIAS));
        double desconto = descontoService.calcularDesconto(valor, pedidosRecentes);
        double impostos = impostoService.calcularImposto(valor);
        Pedido aprovado = new Pedido(0, novo.getCliente(), novo.getEnderecoEntrega(), novo.getDataHoraSubmissao(),
            null, novo.getItens(), Pedido.Status.APROVADO, valor, impostos, desconto, valor - desconto + impostos,
            List.of(new RegistroStatus(Pedido.Status.APROVADO, LocalDateTime.now(clock))));
        return pedidosRepository.salva(aprovado);
    }

    // Regra do UC8: so pode ser cancelado o pedido aprovado e ainda nao pago.
    @Override
    public Pedido cancela(Pedido pedido) {
        if (pedido.getStatus() != Pedido.Status.APROVADO) {
            throw new IllegalStateException("Pedido " + pedido.getId() + " nao pode ser cancelado: status "
                + pedido.getStatus() + " (somente pedidos APROVADOS e ainda nao pagos podem ser cancelados)");
        }
        return pedidosRepository.atualizaStatus(pedido.getId(), Pedido.Status.CANCELADO, LocalDateTime.now(clock));
    }

    // Regra do UC9: so pode ser pago o pedido aprovado (nem cancelado, nem ja pago).
    @Override
    public void validaPagamento(Pedido pedido) {
        if (pedido.getStatus() != Pedido.Status.APROVADO) {
            throw new IllegalStateException("Pedido " + pedido.getId() + " nao pode ser pago: status "
                + pedido.getStatus() + " (somente pedidos APROVADOS podem ser pagos)");
        }
    }

    @Override
    public Pedido registraPagamento(Pedido pedido) {
        validaPagamento(pedido);
        return pedidosRepository.registraPagamento(pedido.getId(), LocalDateTime.now(clock));
    }
}
