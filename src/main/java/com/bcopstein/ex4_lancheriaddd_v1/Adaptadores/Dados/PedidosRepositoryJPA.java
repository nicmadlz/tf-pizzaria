package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.ClienteJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.ItemPedidoJpa;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.PedidoJpa;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.PedidoJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.ProdutoJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

@Repository
@Transactional(readOnly = true)
public class PedidosRepositoryJPA implements PedidosRepository {
    private PedidoJpaRepository pedidoJpaRepository;
    private ClienteJpaRepository clienteJpaRepository;
    private ProdutoJpaRepository produtoJpaRepository;

    public PedidosRepositoryJPA(PedidoJpaRepository pedidoJpaRepository,
                                ClienteJpaRepository clienteJpaRepository,
                                ProdutoJpaRepository produtoJpaRepository) {
        this.pedidoJpaRepository = pedidoJpaRepository;
        this.clienteJpaRepository = clienteJpaRepository;
        this.produtoJpaRepository = produtoJpaRepository;
    }

    @Override
    @Transactional
    public Pedido salva(Pedido pedido) {
        List<ItemPedidoJpa> itens = pedido.getItens().stream()
            .map(item -> new ItemPedidoJpa(produtoJpaRepository.getReferenceById(item.getItem().getId()),
                                           item.getQuantidade()))
            .toList();
        PedidoJpa salvo = pedidoJpaRepository.save(
            new PedidoJpa(clienteJpaRepository.getReferenceById(pedido.getCliente().getCpf()), pedido, itens));
        return new Pedido(salvo.getId(), pedido.getCliente(), pedido.getEnderecoEntrega(),
            pedido.getDataHoraSubmissao(), pedido.getDataHoraPagamento(), pedido.getItens(), pedido.getStatus(),
            pedido.getValor(), pedido.getImpostos(), pedido.getDesconto(), pedido.getValorCobrado(),
            pedido.getHistorico());
    }

    @Override
    public Pedido recuperaPedidosPorId(long id) {
        return pedidoJpaRepository.findById(id).map(PedidoJpa::paraDominio).orElse(null);
    }

    @Override
    @Transactional
    public Pedido atualizaStatus(long id, Pedido.Status novoStatus, LocalDateTime dataHora) {
        PedidoJpa pedidoJpa = pedidoJpaRepository.findById(id).orElse(null);
        if (pedidoJpa == null) {
            return null;
        }
        // A entidade esta gerenciada: a alteracao e gravada com UPDATE no commit (nenhuma linha nova em pedidos)
        pedidoJpa.registraStatus(novoStatus, dataHora);
        return pedidoJpa.paraDominio();
    }

    @Override
    @Transactional
    public Pedido registraPagamento(long id, LocalDateTime dataHora) {
        PedidoJpa pedidoJpa = pedidoJpaRepository.findById(id).orElse(null);
        if (pedidoJpa == null) {
            return null;
        }
        pedidoJpa.registraPagamento(dataHora);
        return pedidoJpa.paraDominio();
    }

    @Override
    public int contaPedidosDesde(String cpfCliente, LocalDateTime desde) {
        return (int) pedidoJpaRepository.contaPorClienteDesde(cpfCliente, desde);
    }

    @Override
    public List<Pedido> listaEntregues(String cpfCliente, LocalDateTime de, LocalDateTime ate) {
        return pedidoJpaRepository.buscaPorClienteStatusEPeriodo(cpfCliente, Pedido.Status.ENTREGUE, de, ate)
            .stream().map(PedidoJpa::paraDominio).toList();
    }
}
