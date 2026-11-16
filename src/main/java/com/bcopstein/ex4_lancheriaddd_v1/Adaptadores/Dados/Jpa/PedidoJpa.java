package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa;

import java.time.LocalDateTime;
import java.util.List;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "pedidos")
public class PedidoJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_cpf")
    private ClienteJpa cliente;

    @Column(nullable = false)
    private String enderecoEntrega;

    @Column(nullable = false)
    private LocalDateTime dataHoraSubmissao;

    private LocalDateTime dataHoraPagamento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Pedido.Status status;

    private double valor;
    private double impostos;
    private double desconto;
    private double valorCobrado;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "pedido_id")
    private List<ItemPedidoJpa> itens;

    protected PedidoJpa() {
    }

    public PedidoJpa(ClienteJpa cliente, Pedido pedido, List<ItemPedidoJpa> itens) {
        this.cliente = cliente;
        this.enderecoEntrega = pedido.getEnderecoEntrega();
        this.dataHoraSubmissao = pedido.getDataHoraSubmissao();
        this.dataHoraPagamento = pedido.getDataHoraPagamento();
        this.status = pedido.getStatus();
        this.valor = pedido.getValor();
        this.impostos = pedido.getImpostos();
        this.desconto = pedido.getDesconto();
        this.valorCobrado = pedido.getValorCobrado();
        this.itens = itens;
    }

    public Long getId() {return id;}

    public Pedido paraDominio() {
        List<ItemPedido> itensDominio = itens.stream().map(ItemPedidoJpa::paraDominio).toList();
        return new Pedido(id, cliente.paraDominio(), enderecoEntrega, dataHoraSubmissao,
                dataHoraPagamento, itensDominio, status, valor, impostos, desconto, valorCobrado);
    }
}
