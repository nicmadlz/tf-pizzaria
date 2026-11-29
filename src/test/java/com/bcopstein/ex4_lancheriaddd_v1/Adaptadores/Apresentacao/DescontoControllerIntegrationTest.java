package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import static org.hamcrest.Matchers.contains;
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
 * Casos de teste de integracao dos casos de uso UC3 e UC4 (Spring + JPA + H2).
 *
 *   CT1: GET /desconto/politicas retorna 200 com 4 politicas
 *   CT2: GET /desconto/politicas marca como corrente somente FidelidadePadrao (valor inicial do banco)
 *   CT3: PUT /desconto/corrente/PromocaoVerao retorna 200 com a politica definida
 *   CT4: depois do PUT, GET /desconto/politicas marca como corrente somente PromocaoVerao (persistiu)
 *   CT5: PUT /desconto/corrente/Inexistente retorna 404
 *   CT6: apos um PUT invalido a politica corrente continua a anterior
 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "ADM") // UC1 a UC5 exigem login (UC1 a UC4 como administrador)
class DescontoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @AfterEach
    void restaurarPoliticaInicial() throws Exception {
        mockMvc.perform(put("/desconto/corrente/FidelidadePadrao")).andExpect(status().isOk());
    }

    @Test
    void ct1_listaAsQuatroPoliticas() throws Exception {
        mockMvc.perform(get("/desconto/politicas"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(4)));
    }

    @Test
    void ct2_marcaFidelidadeComoCorrenteInicialmente() throws Exception {
        mockMvc.perform(get("/desconto/politicas"))
            .andExpect(jsonPath("$[?(@.corrente == true)].codigo", contains("FidelidadePadrao")));
    }

    @Test
    void ct3_defineNovaPoliticaCorrente() throws Exception {
        mockMvc.perform(put("/desconto/corrente/PromocaoVerao"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.codigo").value("PromocaoVerao"))
            .andExpect(jsonPath("$.corrente").value(true));
    }

    @Test
    void ct4_novaPoliticaPersisteNaListagem() throws Exception {
        mockMvc.perform(put("/desconto/corrente/PromocaoVerao")).andExpect(status().isOk());
        mockMvc.perform(get("/desconto/politicas"))
            .andExpect(jsonPath("$[?(@.corrente == true)].codigo", contains("PromocaoVerao")));
    }

    @Test
    void ct5_politicaInexistenteRetorna404() throws Exception {
        mockMvc.perform(put("/desconto/corrente/Inexistente"))
            .andExpect(status().isNotFound());
    }

    @Test
    void ct6_politicaInvalidaNaoAlteraACorrente() throws Exception {
        mockMvc.perform(put("/desconto/corrente/Inexistente")).andExpect(status().isNotFound());
        mockMvc.perform(get("/desconto/politicas"))
            .andExpect(jsonPath("$[?(@.corrente == true)].codigo", contains("FidelidadePadrao")));
    }
}
