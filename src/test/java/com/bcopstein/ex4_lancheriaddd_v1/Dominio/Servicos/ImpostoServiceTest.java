package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos.ImpostoEscalonadoStrategy;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos.ImpostoStrategy;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos.ImpostoUnicoStrategy;

/*
 * Casos de teste do servico de impostos (valores em centavos, base = soma dos itens).
 *
 * Lei LEI-10000 (imposto unico de 10%)
 *   CT1: itens 10000 -> imposto 1000
 *   CT2: itens 5500  -> imposto 550
 *   CT3: itens 0     -> imposto 0
 *
 * Lei LEI-20000 (8% ate 10000, 12% acima)
 *   CT4: itens 10000 -> imposto 800 (limite da faixa)
 *   CT5: itens 10001 -> imposto 1200 (arredondado)
 *   CT6: itens 5000  -> imposto 400
 *
 * Configuracao
 *   CT7: leiAplicada retorna a lei configurada
 *   CT8: lei nao suportada lanca IllegalStateException na criacao do servico
 *   CT9: a lei escolhida define o resultado para o mesmo valor (10000: 1000 contra 800)
 */
class ImpostoServiceTest {

    private final List<ImpostoStrategy> estrategias =
        List.of(new ImpostoUnicoStrategy(), new ImpostoEscalonadoStrategy());

    @Test
    void ct1_leiUnicaAplicaDezPorCento() {
        assertThat(new ImpostoService(estrategias, "LEI-10000").calcularImposto(10000)).isEqualTo(1000);
    }

    @Test
    void ct2_leiUnicaArredondaParaCentavos() {
        assertThat(new ImpostoService(estrategias, "LEI-10000").calcularImposto(5500)).isEqualTo(550);
    }

    @Test
    void ct3_valorZeroNaoTemImposto() {
        assertThat(new ImpostoService(estrategias, "LEI-10000").calcularImposto(0)).isEqualTo(0);
    }

    @Test
    void ct4_leiEscalonadaNoLimiteUsaOitoPorCento() {
        assertThat(new ImpostoService(estrategias, "LEI-20000").calcularImposto(10000)).isEqualTo(800);
    }

    @Test
    void ct5_leiEscalonadaAcimaDoLimiteUsaDozePorCento() {
        assertThat(new ImpostoService(estrategias, "LEI-20000").calcularImposto(10001)).isEqualTo(1200);
    }

    @Test
    void ct6_leiEscalonadaAbaixoDoLimiteUsaOitoPorCento() {
        assertThat(new ImpostoService(estrategias, "LEI-20000").calcularImposto(5000)).isEqualTo(400);
    }

    @Test
    void ct7_informaALeiAplicada() {
        assertThat(new ImpostoService(estrategias, "LEI-20000").leiAplicada()).isEqualTo("LEI-20000");
    }

    @Test
    void ct8_leiNaoSuportadaLancaExcecao() {
        assertThatThrownBy(() -> new ImpostoService(estrategias, "LEI-99999"))
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void ct9_leiEscolhidaDefineOResultado() {
        double unica = new ImpostoService(estrategias, "LEI-10000").calcularImposto(10000);
        double escalonada = new ImpostoService(estrategias, "LEI-20000").calcularImposto(10000);
        assertThat(unica).isNotEqualTo(escalonada);
    }
}
