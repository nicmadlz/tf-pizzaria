package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.LoginRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.UsuariosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;

// UC12 - Entrar no sistema. Confere email e senha; o token e gerado no controller.
@Component
public class EntrarSistemaUC {
    private UsuariosRepository usuariosRepository;
    private PasswordEncoder passwordEncoder;

    @Autowired
    public EntrarSistemaUC(UsuariosRepository usuariosRepository, PasswordEncoder passwordEncoder) {
        this.usuariosRepository = usuariosRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Devolve o usuario se email e senha conferem, ou null caso contrario
    public Usuario run(LoginRequest request) {
        if (request == null || request.email() == null || request.senha() == null) {
            return null;
        }
        Usuario usuario = usuariosRepository.recuperaPorEmail(request.email().trim().toLowerCase());
        // matches() compara a senha digitada com o hash BCrypt guardado no banco
        if (usuario == null || !passwordEncoder.matches(request.senha(), usuario.getSenhaHash())) {
            return null;
        }
        return usuario;
    }
}
