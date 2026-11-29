package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Seguranca.JwtService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;
import com.jayway.jsonpath.JsonPath;

/*
 * Casos de teste de integracao do caso de uso UC8 - Cancelar pedido
 * (Spring + JPA + H2, lei de imposto LEI-10000). Cada teste e desfeito ao final (rollback).
 * Cliente 9001; produto 1 custa 5500; estoque inicial de 30 porcoes por ingrediente.
 *
 *   CT1: cancelar um pedido APROVADO retorna 200 com o mesmo id e status CANCELADO;
 *        o GET de status (UC7) confirma CANCELADO e o historico fica APROVADO, CANCELADO
 *   CT2: cancelar de novo um pedido ja CANCELADO retorna 409
 *   CT3: cancelar um pedido PAGO retorna 409 e o status continua PAGO
 *   CT4: cancelar um pedido que nao existe retorna 404
 */
@SpringBootTest(properties = "imposto.lei=LEI-10000")
@AutoConfigureMockMvc
@Transactional
class PedidoCancelarControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    // Token do cliente 9001 (o pedido e feito em nome de quem esta logado)
    private String token() {
        return jwtService.geraToken(new Usuario("teste@email.com", "x", Usuario.Papel.CLIENTE, "9001"));
    }

    @Autowired
    private PedidosRepository pedidosRepository;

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
    void ct1_cancelaPedidoAprovado() throws Exception {
        int id = submeterPedidoAprovado();

        mockMvc.perform(post("/pedido/" + id + "/cancelar").header("Authorization", "Bearer " + token()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.status").value("CANCELADO"));

        mockMvc.perform(get("/pedido/" + id + "/status").header("Authorization", "Bearer " + token()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("CANCELADO"))
            .andExpect(jsonPath("$.historico", hasSize(2)))
            .andExpect(jsonPath("$.historico[0].status").value("APROVADO"))
            .andExpect(jsonPath("$.historico[1].status").value("CANCELADO"));
    }

    @Test
    void ct2_cancelarDuasVezesRetorna409() throws Exception {
        int id = submeterPedidoAprovado();
        mockMvc.perform(post("/pedido/" + id + "/cancelar").header("Authorization", "Bearer " + token())).andExpect(status().isOk());

        mockMvc.perform(post("/pedido/" + id + "/cancelar").header("Authorization", "Bearer " + token()))
            .andExpect(status().isConflict());
    }

    @Test
    void ct3_cancelarPedidoPagoRetorna409() throws Exception {
        int id = submeterPedidoAprovado();
        // Coloca o pedido em PAGO direto pelo repositorio (o pagamento pelo endpoint e testado no UC9)
        pedidosRepository.atualizaStatus(id, Pedido.Status.PAGO, LocalDateTime.now());

        mockMvc.perform(post("/pedido/" + id + "/cancelar").header("Authorization", "Bearer " + token()))
            .andExpect(status().isConflict());
        mockMvc.perform(get("/pedido/" + id + "/status").header("Authorization", "Bearer " + token()))
            .andExpect(jsonPath("$.status").value("PAGO"));
    }

    @Test
    void ct4_pedidoInexistenteRetorna404() throws Exception {
        mockMvc.perform(post("/pedido/999999/cancelar").header("Authorization", "Bearer " + token()))
            .andExpect(status().isNotFound());
    }
}
