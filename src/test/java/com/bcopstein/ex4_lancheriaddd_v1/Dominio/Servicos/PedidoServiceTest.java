package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

/*
 * Casos de teste unitarios das regras de mudanca de status do servico de pedidos
 * (repositorio, desconto e imposto simulados com Mockito; relogio fixo em 2026-11-11 20:00).
 *
 * UC8 - Cancelar pedido
 *   CT1: pedido APROVADO e cancelado: o repositorio e chamado para atualizar o status para CANCELADO
 *        com a data/hora do relogio, e o pedido devolvido pelo repositorio e retornado
 *   CT2: pedido em qualquer outro status (NOVO, PAGO, AGUARDANDO, PREPARACAO, PRONTO, TRANSPORTE,
 *        ENTREGUE, CANCELADO) lanca IllegalStateException e o repositorio nao e alterado
 *
 * UC9 - Pagar pedido
 *   CT3: pedido APROVADO passa na validacao e o pagamento e registrado no repositorio com a data/hora
 *        do relogio (status PAGO + dataHoraPagamento)
 *   CT4: pedido em qualquer outro status (inclusive PAGO e CANCELADO) e recusado na validacao e no
 *        registro do pagamento com IllegalStateException; o repositorio nao e alterado
 */
class PedidoServiceTest {
    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 11, 11, 20, 0);

    private PedidosRepository pedidosRepository;
    private PedidoService pedidoService;

    @BeforeEach
    void preparar() {
        pedidosRepository = mock(PedidosRepository.class);
        Clock relogio = Clock.fixed(AGORA.atZone(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
        pedidoService = new PedidoService(pedidosRepository, mock(IDescontoService.class),
            mock(IImpostoService.class), relogio);
    }

    private Pedido pedidoCom(Pedido.Status status) {
        return new Pedido(7, new Cliente("9001", "Huguinho", "5199", "Rua A", "h@email.com"), "Rua A",
            AGORA.minusMinutes(10), null, List.of(), status, 5500, 550, 0, 6050);
    }

    @Test
    void ct1_cancelaPedidoAprovado() {
        Pedido cancelado = pedidoCom(Pedido.Status.CANCELADO);
        when(pedidosRepository.atualizaStatus(7, Pedido.Status.CANCELADO, AGORA)).thenReturn(cancelado);

        Pedido resultado = pedidoService.cancela(pedidoCom(Pedido.Status.APROVADO));

        assertThat(resultado).isSameAs(cancelado);
        verify(pedidosRepository).atualizaStatus(7, Pedido.Status.CANCELADO, AGORA);
    }

    @ParameterizedTest
    @EnumSource(value = Pedido.Status.class, names = "APROVADO", mode = EnumSource.Mode.EXCLUDE)
    void ct2_recusaCancelarPedidoQueNaoEstaAprovado(Pedido.Status status) {
        assertThatThrownBy(() -> pedidoService.cancela(pedidoCom(status)))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining(status.name());
        verify(pedidosRepository, never()).atualizaStatus(anyLong(), any(), any());
    }

    @Test
    void ct3_registraPagamentoDePedidoAprovado() {
        Pedido pago = pedidoCom(Pedido.Status.PAGO);
        when(pedidosRepository.registraPagamento(7, AGORA)).thenReturn(pago);
        Pedido aprovado = pedidoCom(Pedido.Status.APROVADO);

        pedidoService.validaPagamento(aprovado);
        Pedido resultado = pedidoService.registraPagamento(aprovado);

        assertThat(resultado).isSameAs(pago);
        verify(pedidosRepository).registraPagamento(7, AGORA);
    }

    @ParameterizedTest
    @EnumSource(value = Pedido.Status.class, names = "APROVADO", mode = EnumSource.Mode.EXCLUDE)
    void ct4_recusaPagarPedidoQueNaoEstaAprovado(Pedido.Status status) {
        assertThatThrownBy(() -> pedidoService.validaPagamento(pedidoCom(status)))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining(status.name());
        assertThatThrownBy(() -> pedidoService.registraPagamento(pedidoCom(status)))
            .isInstanceOf(IllegalStateException.class);
        verify(pedidosRepository, never()).registraPagamento(anyLong(), any());
    }
}
