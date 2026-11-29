package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

/*
 * Casos de teste de integracao dos casos de uso UC11 (cadastro) e UC12 (login),
 * e das regras de acesso dos endpoints. Cada teste e desfeito ao final (rollback).
 * O administrador de teste e criado pelas propriedades admin.email/admin.senha.
 *
 *   CT1: cadastro valido retorna 201 com os dados do cliente e sem a senha
 *   CT2: cadastro com email ja usado retorna 409
 *   CT3: cadastro com senha curta retorna 400
 *   CT4: cadastro com cpf invalido retorna 400
 *   CT5: login correto retorna token de CLIENTE, que acessa o cardapio corrente (UC5)
 *   CT6: login com senha errada retorna 401
 *   CT7: sem token, GET /cardapio/corrente retorna 401
 *   CT8: token adulterado retorna 401
 *   CT9: cliente logado em endpoint de administrador (UC3) retorna 403
 *   CT10: administrador logado acessa UC1 e UC3
 *   CT11: cliente de exemplo do data.sql (9001) faz login com a senha de teste
 */
@SpringBootTest(properties = {"admin.email=adm@teste.com", "admin.senha=senhaDoAdm123",
                              "clientes.senha-teste=senhaClientes123"})
@AutoConfigureMockMvc
@Transactional
class UsuarioControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private ResultActions cadastrar(String cpf, String email, String senha) throws Exception {
        String corpo = "{\"nome\":\"Maria Teste\",\"cpf\":\"" + cpf + "\",\"celular\":\"51999990000\","
            + "\"endereco\":\"Rua Teste, 1\",\"email\":\"" + email + "\",\"senha\":\"" + senha + "\"}";
        return mockMvc.perform(post("/usuario/cadastro").contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    private ResultActions login(String email, String senha) throws Exception {
        String corpo = "{\"email\":\"" + email + "\",\"senha\":\"" + senha + "\"}";
        return mockMvc.perform(post("/usuario/login").contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    private String token(String email, String senha) throws Exception {
        String resposta = login(email, senha).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        return new ObjectMapper().readTree(resposta).get("token").asText();
    }

    @Test
    void ct1_cadastroValido() throws Exception {
        cadastrar("12345678901", "maria@teste.com", "senhaForte1")
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.cpf").value("12345678901"))
            .andExpect(jsonPath("$.email").value("maria@teste.com"))
            .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void ct2_emailRepetidoRetorna409() throws Exception {
        cadastrar("12345678901", "maria@teste.com", "senhaForte1").andExpect(status().isCreated());
        cadastrar("12345678902", "maria@teste.com", "senhaForte1").andExpect(status().isConflict());
    }

    @Test
    void ct3_senhaCurtaRetorna400() throws Exception {
        cadastrar("12345678901", "maria@teste.com", "123").andExpect(status().isBadRequest());
    }

    @Test
    void ct4_cpfInvalidoRetorna400() throws Exception {
        cadastrar("123", "maria@teste.com", "senhaForte1").andExpect(status().isBadRequest());
    }

    @Test
    void ct5_loginCorretoDaAcessoAoCardapio() throws Exception {
        cadastrar("12345678901", "maria@teste.com", "senhaForte1").andExpect(status().isCreated());
        login("maria@teste.com", "senhaForte1")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token", notNullValue()))
            .andExpect(jsonPath("$.papel").value("CLIENTE"));
        String token = token("maria@teste.com", "senhaForte1");
        mockMvc.perform(get("/cardapio/corrente").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
    }

    @Test
    void ct6_senhaErradaRetorna401() throws Exception {
        cadastrar("12345678901", "maria@teste.com", "senhaForte1").andExpect(status().isCreated());
        login("maria@teste.com", "senhaErrada1").andExpect(status().isUnauthorized());
    }

    @Test
    void ct7_semTokenRetorna401() throws Exception {
        mockMvc.perform(get("/cardapio/corrente")).andExpect(status().isUnauthorized());
    }

    @Test
    void ct8_tokenAdulteradoRetorna401() throws Exception {
        cadastrar("12345678901", "maria@teste.com", "senhaForte1").andExpect(status().isCreated());
        String token = token("maria@teste.com", "senhaForte1");
        mockMvc.perform(get("/cardapio/corrente").header("Authorization", "Bearer " + token + "x"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void ct9_clienteNaoAcessaEndpointDeAdministrador() throws Exception {
        cadastrar("12345678901", "maria@teste.com", "senhaForte1").andExpect(status().isCreated());
        String token = token("maria@teste.com", "senhaForte1");
        mockMvc.perform(get("/desconto/politicas").header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
    }

    @Test
    void ct10_administradorAcessaUC1eUC3() throws Exception {
        String token = token("adm@teste.com", "senhaDoAdm123");
        mockMvc.perform(get("/cardapio/lista").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
        mockMvc.perform(get("/desconto/politicas").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
    }

    @Test
    void ct11_clienteDoDataSqlFazLogin() throws Exception {
        login("huguinho.pato@email.com", "senhaClientes123")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.papel").value("CLIENTE"));
    }
}
