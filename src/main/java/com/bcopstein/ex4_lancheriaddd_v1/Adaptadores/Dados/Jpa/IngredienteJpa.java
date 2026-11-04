package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Ingrediente;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "ingredientes")
public class IngredienteJpa {
    @Id
    private long id;

    @Column(nullable = false)
    private String descricao;

    protected IngredienteJpa() {
    }

    public Ingrediente paraDominio() {
        return new Ingrediente(id, descricao);
    }
}
