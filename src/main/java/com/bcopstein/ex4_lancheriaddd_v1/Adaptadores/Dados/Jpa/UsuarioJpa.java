package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class UsuarioJpa {
    @Id
    private String email;

    @Column(nullable = false)
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Usuario.Papel papel;

    @Column(length = 15)
    private String cpf;

    protected UsuarioJpa() {
    }

    public UsuarioJpa(Usuario usuario) {
        this.email = usuario.getEmail();
        this.senhaHash = usuario.getSenhaHash();
        this.papel = usuario.getPapel();
        this.cpf = usuario.getCpf();
    }

    public Usuario paraDominio() {
        return new Usuario(email, senhaHash, papel, cpf);
    }
}
