package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;

public interface UsuariosRepository {
    Usuario recuperaPorEmail(String email);
    void salva(Usuario usuario);
}
