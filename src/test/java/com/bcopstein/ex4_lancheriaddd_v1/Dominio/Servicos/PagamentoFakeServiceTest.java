package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

/*
 * Casos de teste do servico de pagamento "fake" do UC9.
 *
 *   CT1: o pagamento de um pedido aprovado e sempre aprovado
 *   CT2: o pagamento e aprovado para qualquer valor cobrado (0, 1, 6050, 1000000)
 */
class PagamentoFakeServiceTest {
    private final PagamentoFakeService pagamentoService = new PagamentoFakeService();

    private Pedido pedidoComValor(double valorCobrado) {
        return new Pedido(1, new Cliente("9001", "Huguinho", "5199", "Rua A", "h@email.com"), "Rua A",
            LocalDateTime.now(), null, List.of(), Pedido.Status.APROVADO, valorCobrado, 0, 0, valorCobrado);
    }

    @Test
    void ct1_sempreAprova() {
        assertThat(pagamentoService.efetuaPagamento(pedidoComValor(6050))).isTrue();
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, 1, 6050, 1000000})
    void ct2_aprovaQualquerValor(double valor) {
        assertThat(pagamentoService.efetuaPagamento(pedidoComValor(valor))).isTrue();
    }
}
