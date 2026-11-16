package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.UsuarioJpa;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.UsuarioJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.UsuariosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;

@Repository
@Transactional(readOnly = true)
public class UsuariosRepositoryJPA implements UsuariosRepository {
    private UsuarioJpaRepository usuarioJpaRepository;

    public UsuariosRepositoryJPA(UsuarioJpaRepository usuarioJpaRepository) {
        this.usuarioJpaRepository = usuarioJpaRepository;
    }

    @Override
    public Usuario recuperaPorEmail(String email) {
        if (email == null) {
            return null;
        }
        return usuarioJpaRepository.findById(email).map(UsuarioJpa::paraDominio).orElse(null);
    }

    @Override
    @Transactional
    public void salva(Usuario usuario) {
        usuarioJpaRepository.save(new UsuarioJpa(usuario));
    }
}
