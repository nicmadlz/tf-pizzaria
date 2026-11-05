package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/*
 * Casos de teste das estrategias de desconto (valores em centavos).
 *
 * SemDesconto
 *   CT1: valor 10000, 0 pedidos recentes   -> desconto 0
 *   CT2: valor 10000, 10 pedidos recentes  -> desconto 0
 *
 * FidelidadePadrao (7% se mais de 3 pedidos nos ultimos 20 dias)
 *   CT3: valor 10000, 0 pedidos            -> desconto 0
 *   CT4: valor 10000, 3 pedidos (limite)   -> desconto 0
 *   CT5: valor 10000, 4 pedidos            -> desconto 700
 *   CT6: valor 5500, 10 pedidos            -> desconto 385
 *   CT7: valor 0, 10 pedidos               -> desconto 0
 *
 * PromocaoVerao (10% para todos)
 *   CT8: valor 10000, 0 pedidos            -> desconto 1000
 *   CT9: valor 5500, 10 pedidos            -> desconto 550
 *   CT10: valor 0, 0 pedidos               -> desconto 0
 *
 * PromocaoDiaDosPais (15% se valor dos itens >= 10000)
 *   CT11: valor 9999, 0 pedidos            -> desconto 0
 *   CT12: valor 10000, 0 pedidos           -> desconto 1500
 *   CT13: valor 20000, 0 pedidos           -> desconto 3000
 *
 * Identificacao
 *   CT14: cada estrategia expoe o codigo esperado e uma descricao nao vazia
 */
class DescontoStrategiesTest {

    @Nested
    @DisplayName("SemDesconto")
    class SemDesconto {
        private final DescontoStrategy estrategia = new SemDescontoStrategy();

        @Test
        void ct1_semPedidosRecentesNaoTemDesconto() {
            assertThat(estrategia.calcular(10000, 0)).isEqualTo(0);
        }

        @Test
        void ct2_comMuitosPedidosRecentesNaoTemDesconto() {
            assertThat(estrategia.calcular(10000, 10)).isEqualTo(0);
        }
    }

    @Nested
    @DisplayName("FidelidadePadrao")
    class Fidelidade {
        private final DescontoStrategy estrategia = new FidelidadeStrategy();

        @Test
        void ct3_semPedidosRecentesNaoTemDesconto() {
            assertThat(estrategia.calcular(10000, 0)).isEqualTo(0);
        }

        @Test
        void ct4_noLimiteDeTresPedidosNaoTemDesconto() {
            assertThat(estrategia.calcular(10000, 3)).isEqualTo(0);
        }

        @Test
        void ct5_comQuatroPedidosAplicaSetePorCento() {
            assertThat(estrategia.calcular(10000, 4)).isEqualTo(700);
        }

        @Test
        void ct6_arredondaParaCentavos() {
            assertThat(estrategia.calcular(5500, 10)).isEqualTo(385);
        }

        @Test
        void ct7_valorZeroNaoTemDesconto() {
            assertThat(estrategia.calcular(0, 10)).isEqualTo(0);
        }
    }

    @Nested
    @DisplayName("PromocaoVerao")
    class PromocaoVerao {
        private final DescontoStrategy estrategia = new PromocaoVeraoStrategy();

        @Test
        void ct8_aplicaDezPorCentoMesmoSemPedidosRecentes() {
            assertThat(estrategia.calcular(10000, 0)).isEqualTo(1000);
        }

        @Test
        void ct9_aplicaDezPorCentoComPedidosRecentes() {
            assertThat(estrategia.calcular(5500, 10)).isEqualTo(550);
        }

        @Test
        void ct10_valorZeroNaoTemDesconto() {
            assertThat(estrategia.calcular(0, 0)).isEqualTo(0);
        }
    }

    @Nested
    @DisplayName("PromocaoDiaDosPais")
    class PromocaoDiaDosPais {
        private final DescontoStrategy estrategia = new PromocaoDiaDosPaisStrategy();

        @Test
        void ct11_abaixoDoMinimoNaoTemDesconto() {
            assertThat(estrategia.calcular(9999, 0)).isEqualTo(0);
        }

        @Test
        void ct12_noMinimoAplicaQuinzePorCento() {
            assertThat(estrategia.calcular(10000, 0)).isEqualTo(1500);
        }

        @Test
        void ct13_acimaDoMinimoAplicaQuinzePorCento() {
            assertThat(estrategia.calcular(20000, 0)).isEqualTo(3000);
        }
    }

    @Test
    void ct14_estrategiasExpoemCodigoEDescricao() {
        assertThat(new SemDescontoStrategy().getCodigo()).isEqualTo("SemDesconto");
        assertThat(new FidelidadeStrategy().getCodigo()).isEqualTo("FidelidadePadrao");
        assertThat(new PromocaoVeraoStrategy().getCodigo()).isEqualTo("PromocaoVerao");
        assertThat(new PromocaoDiaDosPaisStrategy().getCodigo()).isEqualTo("PromocaoDiaDosPais");
        assertThat(new SemDescontoStrategy().getDescricao()).isNotBlank();
        assertThat(new FidelidadeStrategy().getDescricao()).isNotBlank();
        assertThat(new PromocaoVeraoStrategy().getDescricao()).isNotBlank();
        assertThat(new PromocaoDiaDosPaisStrategy().getDescricao()).isNotBlank();
    }
}
