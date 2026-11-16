package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "itensPedido")
public class ItemPedidoJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "produto_id")
    private ProdutoJpa produto;

    private int quantidade;

    protected ItemPedidoJpa() {
    }

    public ItemPedidoJpa(ProdutoJpa produto, int quantidade) {
        this.produto = produto;
        this.quantidade = quantidade;
    }

    public ItemPedido paraDominio() {
        return new ItemPedido(produto.paraDominio(), quantidade);
    }
}
