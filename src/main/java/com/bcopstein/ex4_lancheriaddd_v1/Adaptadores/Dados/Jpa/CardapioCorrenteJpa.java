package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "cardapio_corrente")
public class CardapioCorrenteJpa {
    public static final int ID_UNICO = 1;

    @Id
    private int id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cardapio_id")
    private CardapioJpa cardapio;

    protected CardapioCorrenteJpa() {
    }

    public CardapioCorrenteJpa(CardapioJpa cardapio) {
        this.id = ID_UNICO;
        this.cardapio = cardapio;
    }

    public CardapioJpa getCardapio() {
        return cardapio;
    }

    public void setCardapio(CardapioJpa cardapio) {
        this.cardapio = cardapio;
    }
}
