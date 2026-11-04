package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa;

import java.util.List;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Receita;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "receitas")
public class ReceitaJpa {
    @Id
    private long id;

    @Column(nullable = false)
    private String titulo;

    @ManyToMany
    @JoinTable(name = "receita_ingrediente",
        joinColumns = @JoinColumn(name = "receita_id"),
        inverseJoinColumns = @JoinColumn(name = "ingrediente_id"))
    private List<IngredienteJpa> ingredientes;

    protected ReceitaJpa() {
    }

    public Receita paraDominio() {
        return new Receita(id, titulo, ingredientes.stream().map(IngredienteJpa::paraDominio).toList());
    }
}
