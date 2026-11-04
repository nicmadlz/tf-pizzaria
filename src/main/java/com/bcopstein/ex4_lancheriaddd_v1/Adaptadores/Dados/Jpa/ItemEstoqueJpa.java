package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemEstoque;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "itensEstoque")
public class ItemEstoqueJpa {
    @Id
    private long id;

    private int quantidade;

    @ManyToOne
    @JoinColumn(name = "ingrediente_id")
    private IngredienteJpa ingrediente;

    protected ItemEstoqueJpa() {
    }

    public ItemEstoque paraDominio() {
        return new ItemEstoque(ingrediente.paraDominio(), quantidade);
    }
}
