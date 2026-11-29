package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados;

import java.time.LocalDateTime;
import java.util.List;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

public interface PedidosRepository {
    Pedido salva(Pedido pedido);
    int contaPedidosDesde(String cpfCliente, LocalDateTime desde);
    List<Pedido> listaEntregues(String cpfCliente, LocalDateTime de, LocalDateTime ate);
    Pedido recuperaPedidosPorId(long id);
    // Altera o status de um pedido ja gravado e registra a mudanca no historico (nao insere outro pedido).
    // Devolve o pedido atualizado ou null se o pedido nao existe.
    Pedido atualizaStatus(long id, Pedido.Status novoStatus, LocalDateTime dataHora);
    // Marca o pedido como PAGO, preenche dataHoraPagamento e registra no historico.
    // Devolve o pedido atualizado ou null se o pedido nao existe.
    Pedido registraPagamento(long id, LocalDateTime dataHora);
}
