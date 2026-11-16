package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Seguranca;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Roda antes de cada requisicao: se vier "Authorization: Bearer <token>" valido,
// marca o usuario como logado, com o papel ROLE_CLIENTE ou ROLE_ADM.
// Se o token faltar ou for invalido, a requisicao segue sem login
// e o SecurityConfig decide se ela pode ou nao continuar.
public class JwtFiltro extends OncePerRequestFilter {
    private final JwtService jwtService;

    public JwtFiltro(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String cabecalho = request.getHeader("Authorization");
        if (cabecalho != null && cabecalho.startsWith("Bearer ")) {
            try {
                UsuarioLogado usuario = jwtService.validaToken(cabecalho.substring(7));
                var papel = new SimpleGrantedAuthority("ROLE_" + usuario.papel().name());
                var autenticacao = new UsernamePasswordAuthenticationToken(usuario, null, List.of(papel));
                SecurityContextHolder.getContext().setAuthentication(autenticacao);
            } catch (JwtException | IllegalArgumentException e) {
                // token invalido: nao autentica
            }
        }
        chain.doFilter(request, response);
    }
}
