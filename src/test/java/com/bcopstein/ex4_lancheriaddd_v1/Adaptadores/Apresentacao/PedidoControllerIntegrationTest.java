package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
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

/*
 * Casos de teste de integracao do caso de uso UC6 (Spring + JPA + H2, lei de imposto LEI-10000,
 * politica de desconto inicial FidelidadePadrao). Cada teste e desfeito ao final (rollback).
 * Cliente 9001; produto 1 custa 5500 e produto 3 custa 4000; estoque inicial de 30 porcoes por ingrediente.
 *
 *   CT1: POST /pedido com produto 1 x2 retorna APROVADO com id, valor 11000, imposto 1100,
 *        desconto 0 e valor cobrado 12100
 *   CT2: POST /pedido com produto 3 x31 (mais que o estoque) retorna NEGADO, sem id,
 *        listando o produto 3 como indisponivel
 *   CT3: apos 4 pedidos aprovados, o 5o recebe desconto de 7% (produto 1 x1: desconto 385)
 *   CT4: cliente inexistente retorna 400
 *   CT5: produto inexistente retorna 400
 *   CT6: pedido sem itens retorna 400
 */
@SpringBootTest(properties = "imposto.lei=LEI-10000")
@AutoConfigureMockMvc
@Transactional
class PedidoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private ResultActions submeter(String cpf, String itensJson) throws Exception {
        String corpo = "{\"cpf\":\"" + cpf + "\",\"enderecoEntrega\":\"Rua das Flores, 100\",\"itens\":" + itensJson + "}";
        return mockMvc.perform(post("/pedido").contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    @Test
    void ct1_aprovaPedidoEcalculaValores() throws Exception {
        submeter("9001", "[{\"produtoId\":1,\"quantidade\":2}]")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("APROVADO"))
            .andExpect(jsonPath("$.id", notNullValue()))
            .andExpect(jsonPath("$.valor").value(11000.0))
            .andExpect(jsonPath("$.impostos").value(1100.0))
            .andExpect(jsonPath("$.desconto").value(0.0))
            .andExpect(jsonPath("$.valorCobrado").value(12100.0))
            .andExpect(jsonPath("$.itensIndisponiveis", hasSize(0)));
    }

    @Test
    void ct2_negaPedidoPorFaltaDeIngredientes() throws Exception {
        submeter("9001", "[{\"produtoId\":3,\"quantidade\":31}]")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("NEGADO"))
            .andExpect(jsonPath("$.id").doesNotExist())
            .andExpect(jsonPath("$.itensIndisponiveis", hasSize(1)))
            .andExpect(jsonPath("$.itensIndisponiveis[0].produtoId").value(3));
    }

    @Test
    void ct3_quintoPedidoRecebeDescontoDeFidelidade() throws Exception {
        for (int i = 0; i < 4; i++) {
            submeter("9001", "[{\"produtoId\":1,\"quantidade\":1}]").andExpect(status().isOk());
        }
        submeter("9001", "[{\"produtoId\":1,\"quantidade\":1}]")
            .andExpect(jsonPath("$.desconto").value(385.0))
            .andExpect(jsonPath("$.valorCobrado").value(5500.0 - 385.0 + 550.0));
    }

    @Test
    void ct4_clienteInexistenteRetorna400() throws Exception {
        submeter("0000", "[{\"produtoId\":1,\"quantidade\":1}]").andExpect(status().isBadRequest());
    }

    @Test
    void ct5_produtoInexistenteRetorna400() throws Exception {
        submeter("9001", "[{\"produtoId\":99,\"quantidade\":1}]").andExpect(status().isBadRequest());
    }

    @Test
    void ct6_pedidoSemItensRetorna400() throws Exception {
        submeter("9001", "[]").andExpect(status().isBadRequest());
    }
}
