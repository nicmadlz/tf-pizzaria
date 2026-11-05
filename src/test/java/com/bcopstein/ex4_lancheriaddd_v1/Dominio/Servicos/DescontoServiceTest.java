package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PoliticaDescontoRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.PoliticaDesconto;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos.FidelidadeStrategy;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos.PromocaoDiaDosPaisStrategy;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos.PromocaoVeraoStrategy;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos.SemDescontoStrategy;

/*
 * Casos de teste do servico de descontos (repositorio em memoria, 4 estrategias registradas).
 *
 *   CT1: listarPoliticas retorna as 4 politicas ordenadas por codigo
 *        (FidelidadePadrao, PromocaoDiaDosPais, PromocaoVerao, SemDesconto)
 *   CT2: recuperaPoliticaCorrente retorna a politica gravada no repositorio
 *   CT3: definirPoliticaCorrente com codigo valido grava no repositorio e retorna a politica
 *   CT4: definirPoliticaCorrente com codigo inexistente lanca IllegalArgumentException
 *        e nao altera a politica corrente
 *   CT5: calcularDesconto usa a politica corrente (FidelidadePadrao, 10000, 4 pedidos -> 700)
 *   CT6: apos trocar a politica, calcularDesconto usa a nova (PromocaoVerao, 10000, 0 pedidos -> 1000)
 *   CT7: politica corrente gravada com codigo desconhecido lanca IllegalStateException
 *   CT8: SemDesconto como politica corrente resulta em desconto 0
 */
class DescontoServiceTest {

    private RepositorioEmMemoria repositorio;
    private DescontoService servico;

    @BeforeEach
    void preparar() {
        repositorio = new RepositorioEmMemoria("FidelidadePadrao");
        servico = new DescontoService(
            List.of(new SemDescontoStrategy(), new FidelidadeStrategy(),
                    new PromocaoVeraoStrategy(), new PromocaoDiaDosPaisStrategy()),
            repositorio);
    }

    @Test
    void ct1_listaTodasAsPoliticasOrdenadasPorCodigo() {
        List<String> codigos = servico.listarPoliticas().stream().map(PoliticaDesconto::codigo).toList();
        assertThat(codigos).containsExactly("FidelidadePadrao", "PromocaoDiaDosPais", "PromocaoVerao", "SemDesconto");
    }

    @Test
    void ct2_recuperaPoliticaCorrente() {
        assertThat(servico.recuperaPoliticaCorrente().codigo()).isEqualTo("FidelidadePadrao");
    }

    @Test
    void ct3_defineNovaPoliticaCorrente() {
        PoliticaDesconto politica = servico.definirPoliticaCorrente("PromocaoVerao");
        assertThat(politica.codigo()).isEqualTo("PromocaoVerao");
        assertThat(repositorio.recuperaCodigoCorrente()).isEqualTo("PromocaoVerao");
    }

    @Test
    void ct4_politicaInexistenteLancaExcecaoENaoAltera() {
        assertThatThrownBy(() -> servico.definirPoliticaCorrente("Inexistente"))
            .isInstanceOf(IllegalArgumentException.class);
        assertThat(repositorio.recuperaCodigoCorrente()).isEqualTo("FidelidadePadrao");
    }

    @Test
    void ct5_calculaDescontoComPoliticaCorrente() {
        assertThat(servico.calcularDesconto(10000, 4)).isEqualTo(700);
    }

    @Test
    void ct6_calculaDescontoComNovaPoliticaAposTroca() {
        servico.definirPoliticaCorrente("PromocaoVerao");
        assertThat(servico.calcularDesconto(10000, 0)).isEqualTo(1000);
    }

    @Test
    void ct7_politicaCorrenteDesconhecidaLancaIllegalState() {
        repositorio.definirCodigoCorrente("Desconhecida");
        assertThatThrownBy(() -> servico.calcularDesconto(10000, 4))
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void ct8_semDescontoNaoAbate() {
        servico.definirPoliticaCorrente("SemDesconto");
        assertThat(servico.calcularDesconto(10000, 10)).isEqualTo(0);
    }

    private static class RepositorioEmMemoria implements PoliticaDescontoRepository {
        private String codigo;

        RepositorioEmMemoria(String codigo) {
            this.codigo = codigo;
        }

        @Override
        public String recuperaCodigoCorrente() {
            return codigo;
        }

        @Override
        public void definirCodigoCorrente(String codigo) {
            this.codigo = codigo;
        }
    }
}
