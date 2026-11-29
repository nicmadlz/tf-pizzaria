package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Seguranca;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

// Gera e valida os tokens JWT (assinados com HMAC-SHA256).
@Service
public class JwtService {
    private static final long VALIDADE_MS = 60 * 60 * 1000; // 1 hora

    private final SecretKey chave;

    // O segredo vem da variavel de ambiente JWT_SEGREDO (minimo 32 caracteres).
    // Se nao for informado, gera uma chave aleatoria: funciona, mas os tokens
    // deixam de valer sempre que o servidor reinicia.
    public JwtService(@Value("${jwt.segredo:}") String segredo) {
        if (segredo == null || segredo.isBlank()) {
            this.chave = Jwts.SIG.HS256.key().build();
        } else {
            this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        }
    }

    public String geraToken(Usuario usuario) {
        Date agora = new Date();
        JwtBuilder token = Jwts.builder()
            .subject(usuario.getEmail())
            .claim("papel", usuario.getPapel().name())
            .issuedAt(agora)
            .expiration(new Date(agora.getTime() + VALIDADE_MS));
        if (usuario.getCpf() != null) {
            token.claim("cpf", usuario.getCpf());
        }
        return token.signWith(chave).compact();
    }

    // Lanca JwtException se o token for invalido, adulterado ou estiver expirado.
    public UsuarioLogado validaToken(String token) {
        Claims dados = Jwts.parser().verifyWith(chave).build().parseSignedClaims(token).getPayload();
        return new UsuarioLogado(dados.getSubject(),
                                 dados.get("cpf", String.class),
                                 Usuario.Papel.valueOf(dados.get("papel", String.class)));
    }
}
