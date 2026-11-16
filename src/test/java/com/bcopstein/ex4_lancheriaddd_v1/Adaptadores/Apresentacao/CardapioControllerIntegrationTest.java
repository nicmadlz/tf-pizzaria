package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/*
 * Casos de teste de integracao do caso de uso UC5 (Spring + JPA + H2).
 *
 *   CT1: GET /cardapio/1 retorna 200 com titulo e 3 itens
 *   CT2: GET /cardapio/1 marca o produto 2 como sugestao do chef
 *   CT3: GET /cardapio/999 retorna 404
 *   CT4: GET /cardapio/corrente retorna o cardapio inicial (id 1, 3 itens)
 *   CT5: depois de PUT /cardapio/corrente/2, GET /cardapio/corrente retorna o cardapio 2
 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "ADM") // UC1 a UC5 exigem login (UC1 a UC4 como administrador)
class CardapioControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @AfterEach
    void restauraCardapioInicial() throws Exception {
        mockMvc.perform(put("/cardapio/corrente/1")).andExpect(status().isOk());
    }

    @Test
    void ct1_retornaTituloEItens() throws Exception {
        mockMvc.perform(get("/cardapio/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.titulo").value("Cardapio de Agosto"))
            .andExpect(jsonPath("$.itens", hasSize(3)));
    }

    @Test
    void ct2_marcaSugestaoDoChef() throws Exception {
        mockMvc.perform(get("/cardapio/1"))
            .andExpect(jsonPath("$.itens[?(@.indicacao == true)]", hasSize(1)));
    }

    @Test
    void ct3_cardapioInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/cardapio/999")).andExpect(status().isNotFound());
    }

    @Test
    void ct4_retornaCardapioCorrenteInicial() throws Exception {
        mockMvc.perform(get("/cardapio/corrente"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.titulo").value("Cardapio de Agosto"))
            .andExpect(jsonPath("$.itens", hasSize(3)));
    }

    @Test
    void ct5_correnteAcompanhaMudanca() throws Exception {
        mockMvc.perform(put("/cardapio/corrente/2")).andExpect(status().isOk());
        mockMvc.perform(get("/cardapio/corrente"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.titulo").value("Cardapio de Setembro"))
            .andExpect(jsonPath("$.itens", hasSize(2)));
    }
}
