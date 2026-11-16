package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.util.List;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

public interface IPedidoService {
    Pedido criaPedidoNovo(Cliente cliente, String enderecoEntrega, List<ItemPedido> itens);
    Pedido aprova(Pedido pedidoNovo);
    // Cancela um pedido APROVADO (ainda nao pago); qualquer outro status lanca IllegalStateException
    Pedido cancela(Pedido pedido);
    // Verifica se o pedido pode ser pago (somente APROVADO); senao lanca IllegalStateException
    void validaPagamento(Pedido pedido);
    // Registra o pagamento: status PAGO + data/hora do pagamento
    Pedido registraPagamento(Pedido pedido);
}
