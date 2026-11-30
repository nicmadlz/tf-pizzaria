package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import static org.hamcrest.Matchers.hasSize;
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
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Seguranca.JwtService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;
import com.jayway.jsonpath.JsonPath;

/*
 * Casos de teste de integracao do caso de uso UC7 - Solicitar status de pedido
 * (Spring + JPA + H2, lei de imposto LEI-10000). Cada teste e desfeito ao final (rollback).
 * Cliente 9001; produto 1 custa 5500; estoque inicial de 30 porcoes por ingrediente.
 *
 *   CT1: apos submeter um pedido aprovado (UC6), GET /pedido/{id}/status retorna 200
 *        com o mesmo id e status APROVADO
 *   CT2: GET /pedido/{id}/status de um pedido que nao existe retorna 404
 *   CT3: o pedido recem-aprovado tem historico com um unico registro: APROVADO, com data/hora
 *   CT4: outro cliente (9002) recebe 404 ao consultar, cancelar ou pagar o pedido do 9001 (UC7, UC8, UC9)
 */
@SpringBootTest(properties = "imposto.lei=LEI-10000")
@AutoConfigureMockMvc
@Transactional
class PedidoStatusControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    // Token do cliente 9001 (o pedido e feito em nome de quem esta logado)
    private String token() {
        return jwtService.geraToken(new Usuario("teste@email.com", "x", Usuario.Papel.CLIENTE, "9001"));
    }

    // Submete um pedido pelo endpoint do UC6 e devolve o id gerado
    private int submeterPedidoAprovado() throws Exception {
        String corpo = "{\"cpf\":\"9001\",\"enderecoEntrega\":\"Rua das Flores, 100\","
            + "\"itens\":[{\"produtoId\":1,\"quantidade\":1}]}";
        String resposta = mockMvc.perform(post("/pedido").header("Authorization", "Bearer " + token()).contentType(MediaType.APPLICATION_JSON).content(corpo))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.id");
    }

    @Test
    void ct1_retornaStatusDoPedidoAprovado() throws Exception {
        int id = submeterPedidoAprovado();

        mockMvc.perform(get("/pedido/" + id + "/status").header("Authorization", "Bearer " + token()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.status").value("APROVADO"));
    }

    @Test
    void ct3_historicoTemORegistroDeAprovacao() throws Exception {
        int id = submeterPedidoAprovado();

        mockMvc.perform(get("/pedido/" + id + "/status").header("Authorization", "Bearer " + token()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.historico", hasSize(1)))
            .andExpect(jsonPath("$.historico[0].status").value("APROVADO"))
            .andExpect(jsonPath("$.historico[0].dataHora", notNullValue()));
    }

    @Test
    void ct2_pedidoInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/pedido/999999/status").header("Authorization", "Bearer " + token()))
            .andExpect(status().isNotFound());
    }

    @Test
    void ct4_outroClienteNaoConsultaCancelaNemPagaOPedido() throws Exception {
        int id = submeterPedidoAprovado();
        String tokenOutroCliente = jwtService.geraToken(
            new Usuario("outro@email.com", "x", Usuario.Papel.CLIENTE, "9002"));

        mockMvc.perform(get("/pedido/" + id + "/status").header("Authorization", "Bearer " + tokenOutroCliente))
            .andExpect(status().isNotFound());
        mockMvc.perform(post("/pedido/" + id + "/cancelar").header("Authorization", "Bearer " + tokenOutroCliente))
            .andExpect(status().isNotFound());
        mockMvc.perform(post("/pedido/" + id + "/pagar").header("Authorization", "Bearer " + tokenOutroCliente))
            .andExpect(status().isNotFound());

        // O pedido continua intacto para o dono
        mockMvc.perform(get("/pedido/" + id + "/status").header("Authorization", "Bearer " + token()))
            .andExpect(jsonPath("$.status").value("APROVADO"));
    }
}
