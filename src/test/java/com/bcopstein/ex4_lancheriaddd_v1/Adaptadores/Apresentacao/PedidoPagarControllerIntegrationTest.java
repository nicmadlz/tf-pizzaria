package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import static org.hamcrest.Matchers.containsString;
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
 * Casos de teste de integracao do caso de uso UC9 - Pagar pedido
 * (Spring + JPA + H2, lei de imposto LEI-10000). Cada teste e desfeito ao final (rollback).
 * Cliente 9001; produto 1 custa 5500; estoque inicial de 30 porcoes por ingrediente.
 * A cozinha espera 3600 s para comecar o preparo: assim a simulacao (que roda em outra thread e nao
 * enxerga a transacao do teste) nao dispara durante o teste. As transicoes da cozinha e da entrega
 * sao testadas em CozinhaServiceTest e EntregaServiceTest.
 *
 *   CT1: pagar um pedido APROVADO retorna 200 com o numero do pedido, status PAGO, data/hora do
 *        pagamento e uma mensagem que informa o numero do pedido
 *   CT2: pagar duas vezes o mesmo pedido retorna 409 na segunda vez
 *   CT3: pagar um pedido CANCELADO (UC8) retorna 409
 *   CT4: pagar um pedido que nao existe retorna 404
 *   CT5: depois de pago, cancelar o pedido (UC8) retorna 409
 *   CT6: depois de pago, o historico do GET de status (UC7) e APROVADO, PAGO, AGUARDANDO (pedido
 *        entregue a cozinha), todos com data/hora
 */
@SpringBootTest(properties = {"imposto.lei=LEI-10000", "pizzaria.cozinha.tempo-espera-segundos=3600"})
@AutoConfigureMockMvc
@Transactional
class PedidoPagarControllerIntegrationTest {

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
    void ct1_pagaPedidoAprovado() throws Exception {
        int id = submeterPedidoAprovado();

        mockMvc.perform(post("/pedido/" + id + "/pagar").header("Authorization", "Bearer " + token()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.status").value("PAGO"))
            .andExpect(jsonPath("$.dataHoraPagamento", notNullValue()))
            .andExpect(jsonPath("$.mensagem", containsString("numero do seu pedido e " + id)));
    }

    @Test
    void ct2_pagarDuasVezesRetorna409() throws Exception {
        int id = submeterPedidoAprovado();
        mockMvc.perform(post("/pedido/" + id + "/pagar").header("Authorization", "Bearer " + token())).andExpect(status().isOk());

        mockMvc.perform(post("/pedido/" + id + "/pagar").header("Authorization", "Bearer " + token()))
            .andExpect(status().isConflict());
    }

    @Test
    void ct3_pagarPedidoCanceladoRetorna409() throws Exception {
        int id = submeterPedidoAprovado();
        mockMvc.perform(post("/pedido/" + id + "/cancelar").header("Authorization", "Bearer " + token())).andExpect(status().isOk());

        mockMvc.perform(post("/pedido/" + id + "/pagar").header("Authorization", "Bearer " + token()))
            .andExpect(status().isConflict());
    }

    @Test
    void ct4_pedidoInexistenteRetorna404() throws Exception {
        mockMvc.perform(post("/pedido/999999/pagar").header("Authorization", "Bearer " + token()))
            .andExpect(status().isNotFound());
    }

    @Test
    void ct5_cancelarDepoisDePagoRetorna409() throws Exception {
        int id = submeterPedidoAprovado();
        mockMvc.perform(post("/pedido/" + id + "/pagar").header("Authorization", "Bearer " + token())).andExpect(status().isOk());

        mockMvc.perform(post("/pedido/" + id + "/cancelar").header("Authorization", "Bearer " + token()))
            .andExpect(status().isConflict());
    }

    @Test
    void ct6_historicoRegistraAprovacaoEPagamento() throws Exception {
        int id = submeterPedidoAprovado();
        mockMvc.perform(post("/pedido/" + id + "/pagar").header("Authorization", "Bearer " + token())).andExpect(status().isOk());

        mockMvc.perform(get("/pedido/" + id + "/status").header("Authorization", "Bearer " + token()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.historico[0].status").value("APROVADO"))
            .andExpect(jsonPath("$.historico[0].dataHora", notNullValue()))
            .andExpect(jsonPath("$.historico[1].status").value("PAGO"))
            .andExpect(jsonPath("$.historico[1].dataHora", notNullValue()))
            .andExpect(jsonPath("$.historico[2].status").value("AGUARDANDO"))
            .andExpect(jsonPath("$.historico[2].dataHora", notNullValue()));
    }
}
