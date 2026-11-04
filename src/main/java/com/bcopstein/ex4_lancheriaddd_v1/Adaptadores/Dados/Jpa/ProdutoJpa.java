package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "produtos")
public class ProdutoJpa {
    @Id
    private long id;

    @Column(nullable = false)
    private String descricao;

    private int preco;

    @ManyToOne
    @JoinColumn(name = "receita_id")
    private ReceitaJpa receita;

    protected ProdutoJpa() {
    }

    public Produto paraDominio() {
        return new Produto(id, descricao, receita.paraDominio(), preco);
    }
}
