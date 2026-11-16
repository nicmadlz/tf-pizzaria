package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "clientes")
public class ClienteJpa {
    @Id
    @Column(length = 15)
    private String cpf;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 20)
    private String celular;

    @Column(nullable = false)
    private String endereco;

    @Column(nullable = false)
    private String email;

    protected ClienteJpa() {
    }

    public ClienteJpa(Cliente cliente) {
        this.cpf = cliente.getCpf();
        this.nome = cliente.getNome();
        this.celular = cliente.getCelular();
        this.endereco = cliente.getEndereco();
        this.email = cliente.getEmail();
    }

    public Cliente paraDominio() {
        return new Cliente(cpf, nome, celular, endereco, email);
    }
}
