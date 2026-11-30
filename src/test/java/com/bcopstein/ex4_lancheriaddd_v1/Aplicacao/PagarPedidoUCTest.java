package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.PagarPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.ICozinhaService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.IPagamentoService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.IPedidoService;

/*
 * Casos de teste unitarios do caso de uso UC9 - Pagar pedido (todas as dependencias simuladas).
 * Verificam a orquestracao: validar -> cobrar -> registrar pagamento -> entregar a cozinha.
 *
 *   CT1: pedido aprovado: valida, cobra, registra o pagamento e entrega a cozinha, nessa ordem;
 *        a resposta traz o id, o status PAGO e a data/hora do pagamento
 *   CT2: pedido inexistente devolve null e nada mais acontece
 *   CT3: pedido que nao pode ser pago (validacao lanca IllegalStateException): nao cobra,
 *        nao registra e nao vai para a cozinha
 *   CT4: pagamento recusado lanca IllegalStateException e o pedido nao e registrado nem vai para a cozinha
 */
class PagarPedidoUCTest {
    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 11, 11, 20, 0);

    private PedidosRepository pedidosRepository;
    private IPedidoService pedidoService;
    private IPagamentoService pagamentoService;
    private ICozinhaService cozinhaService;
    private PagarPedidoUC uc;

    private Pedido aprovado;
    private Pedido pago;

    @BeforeEach
    void preparar() {
        pedidosRepository = mock(PedidosRepository.class);
        pedidoService = mock(IPedidoService.class);
        pagamentoService = mock(IPagamentoService.class);
        cozinhaService = mock(ICozinhaService.class);
        uc = new PagarPedidoUC(pedidosRepository, pedidoService, pagamentoService, cozinhaService);

        Cliente cliente = new Cliente("9001", "Huguinho", "5199", "Rua A", "h@email.com");
        aprovado = new Pedido(5, cliente, "Rua A", AGORA, null, List.of(), Pedido.Status.APROVADO, 5500, 550, 0, 6050);
        pago = new Pedido(5, cliente, "Rua A", AGORA, AGORA, List.of(), Pedido.Status.PAGO, 5500, 550, 0, 6050);
        when(pedidosRepository.recuperaPedidosPorId(5)).thenReturn(aprovado);
        when(pagamentoService.efetuaPagamento(aprovado)).thenReturn(true);
        when(pedidoService.registraPagamento(aprovado)).thenReturn(pago);
    }

    @Test
    void ct1_pagaEEntregaACozinha() {
        PagarPedidoResponse response = uc.run(5, "9001");

        assertThat(response).isEqualTo(new PagarPedidoResponse(5, Pedido.Status.PAGO, AGORA));
        InOrder ordem = inOrder(pedidoService, pagamentoService, cozinhaService);
        ordem.verify(pedidoService).validaPagamento(aprovado);
        ordem.verify(pagamentoService).efetuaPagamento(aprovado);
        ordem.verify(pedidoService).registraPagamento(aprovado);
        ordem.verify(cozinhaService).chegadaDePedido(pago);
    }

    @Test
    void ct2_pedidoInexistenteDevolveNull() {
        assertThat(uc.run(99, "9001")).isNull();
        verifyNoInteractions(pedidoService, pagamentoService, cozinhaService);
    }

    @Test
    void ct3_pedidoQueNaoPodeSerPagoNaoECobrado() {
        doThrow(new IllegalStateException("status PAGO")).when(pedidoService).validaPagamento(aprovado);

        assertThatThrownBy(() -> uc.run(5, "9001")).isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(pagamentoService, cozinhaService);
        verify(pedidoService, never()).registraPagamento(any());
    }

    @Test
    void ct4_pagamentoRecusadoNaoRegistraNemVaiParaACozinha() {
        when(pagamentoService.efetuaPagamento(aprovado)).thenReturn(false);

        assertThatThrownBy(() -> uc.run(5, "9001")).isInstanceOf(IllegalStateException.class);
        verify(pedidoService, never()).registraPagamento(any());
        verifyNoInteractions(cozinhaService);
    }
}
