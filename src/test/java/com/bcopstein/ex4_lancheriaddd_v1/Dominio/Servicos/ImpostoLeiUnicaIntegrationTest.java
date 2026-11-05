package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/*
 * Caso de teste de integracao da configuracao do imposto por propriedade (variavel IMPOSTO_LEI).
 *
 *   CT1: com imposto.lei=LEI-10000 o servico injetado aplica a lei LEI-10000 (10000 -> 1000)
 */
@SpringBootTest(properties = "imposto.lei=LEI-10000")
class ImpostoLeiUnicaIntegrationTest {

    @Autowired
    private IImpostoService impostoService;

    @Test
    void ct1_aplicaALeiConfigurada() {
        assertThat(impostoService.leiAplicada()).isEqualTo("LEI-10000");
        assertThat(impostoService.calcularImposto(10000)).isEqualTo(1000);
    }
}
