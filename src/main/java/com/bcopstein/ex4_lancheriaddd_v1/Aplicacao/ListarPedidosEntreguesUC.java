package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

// UC10 - Listar os pedidos entregues do cliente entre duas datas (inclusive).
@Component
public class ListarPedidosEntreguesUC {
    private PedidosRepository pedidosRepository;

    @Autowired
    public ListarPedidosEntreguesUC(PedidosRepository pedidosRepository) {
        this.pedidosRepository = pedidosRepository;
    }

    public List<Pedido> run(String cpfCliente, LocalDate de, LocalDate ate) {
        if (de == null || ate == null) {
            throw new IllegalArgumentException("Informe as datas inicial e final");
        }
        if (de.isAfter(ate)) {
            throw new IllegalArgumentException("A data inicial deve ser anterior ou igual a final");
        }
        // TODO: hoje filtra pela data de submissao do pedido. Quando o historico de status
        // do UC9 (pessoa 3) estiver pronto, trocar pela data em que o pedido ficou ENTREGUE.
        return pedidosRepository.listaEntregues(cpfCliente, de.atStartOfDay(), ate.atTime(LocalTime.MAX));
    }
}
