package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Seguranca;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;

// Dados de quem fez a requisicao, lidos do token JWT.
// Nos controllers: @AuthenticationPrincipal UsuarioLogado usuario
public record UsuarioLogado(String email, String cpf, Usuario.Papel papel) {}
