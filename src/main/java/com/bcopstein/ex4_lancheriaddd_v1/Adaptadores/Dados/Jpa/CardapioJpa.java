package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa;

import java.util.List;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.CabecalhoCardapio;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cardapio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "cardapios")
public class CardapioJpa {
    @Id
    private long id;

    @Column(nullable = false)
    private String titulo;

    @ManyToMany
    @JoinTable(name = "cardapio_produto",
        joinColumns = @JoinColumn(name = "cardapio_id"),
        inverseJoinColumns = @JoinColumn(name = "produto_id"))
    private List<ProdutoJpa> produtos;

    protected CardapioJpa() {
    }

    public CabecalhoCardapio cabecalhoParaDominio() {
        return new CabecalhoCardapio(id, titulo);
    }

    public Cardapio paraDominio() {
        return new Cardapio(cabecalhoParaDominio(), produtos.stream().map(ProdutoJpa::paraDominio).toList());
    }
}
