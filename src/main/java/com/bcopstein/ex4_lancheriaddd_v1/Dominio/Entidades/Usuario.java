package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades;

// Login do sistema. O email e o "usuario"; a senha fica guardada so como hash (BCrypt).
// O cpf liga o usuario ao seu Cliente (o administrador nao tem cpf).
public class Usuario {
    public enum Papel {
        CLIENTE,
        ADM
    }
    private String email;
    private String senhaHash;
    private Papel papel;
    private String cpf;

    public Usuario(String email, String senhaHash, Papel papel, String cpf) {
        this.email = email;
        this.senhaHash = senhaHash;
        this.papel = papel;
        this.cpf = cpf;
    }

    public String getEmail() { return email; }
    public String getSenhaHash() { return senhaHash; }
    public Papel getPapel() { return papel; }
    public String getCpf() { return cpf; }
}
