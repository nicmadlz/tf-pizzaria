package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "politica_desconto_corrente")
public class PoliticaDescontoCorrenteJpa {
    public static final int ID_UNICO = 1;

    @Id
    private int id;

    @Column(nullable = false)
    private String codigo;

    protected PoliticaDescontoCorrenteJpa() {
    }

    public PoliticaDescontoCorrenteJpa(String codigo) {
        this.id = ID_UNICO;
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }
}
