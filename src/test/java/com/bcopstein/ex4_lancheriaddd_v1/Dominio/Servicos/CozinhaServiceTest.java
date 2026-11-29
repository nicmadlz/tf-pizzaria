package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

/*
 * Casos de teste unitarios da cozinha simulada (UC9). O repositorio e a entrega sao mocks; o agendador
 * tambem e um mock que so guarda as tarefas, e o teste as executa na ordem ("avanca o tempo"),
 * sem esperar tempo real e sem outra thread. Relogio fixo em 2026-11-11 20:00; espera 1 s e preparo 5 s.
 *
 *   CT1: na chegada o pedido e gravado como AGUARDANDO (com data/hora) e o inicio do preparo e agendado
 *        para daqui a 1 s
 *   CT2: o pedido passa por AGUARDANDO, PREPARACAO e PRONTO, nessa ordem, cada um gravado com data/hora;
 *        o preparo dura 5 s e, ao ficar PRONTO, o pedido e encaminhado para a entrega
 *   CT3: com dois pedidos, ambos ficam AGUARDANDO, mas o segundo so entra em PREPARACAO depois que o
 *        primeiro fica PRONTO (a cozinha prepara um pedido por vez, na ordem de chegada)
 *   CT4: se o pedido nao existe mais no banco ao ficar pronto, ele nao vai para a entrega e a cozinha
 *        continua atendendo a fila
 */
class CozinhaServiceTest {
    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 11, 11, 20, 0);

    private PedidosRepository pedidosRepository;
    private IEntregaService entregaService;
    private ScheduledExecutorService scheduler;
    private final Queue<Runnable> tarefasAgendadas = new LinkedList<>();
    private final List<Long> atrasosAgendados = new ArrayList<>();
    private CozinhaService cozinha;

    @BeforeEach
    void preparar() {
        pedidosRepository = mock(PedidosRepository.class);
        entregaService = mock(IEntregaService.class);
        scheduler = mock(ScheduledExecutorService.class);
        when(scheduler.schedule(any(Runnable.class), anyLong(), any(TimeUnit.class))).thenAnswer(inv -> {
            tarefasAgendadas.add(inv.getArgument(0));
            atrasosAgendados.add(inv.getArgument(1));
            return null;
        });
        // O repositorio devolve o pedido com o novo status, como o repositorio JPA faz
        when(pedidosRepository.atualizaStatus(anyLong(), any(), any()))
            .thenAnswer(inv -> pedido(inv.getArgument(0), inv.getArgument(1)));
        Clock relogio = Clock.fixed(AGORA.atZone(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
        cozinha = new CozinhaService(pedidosRepository, entregaService, scheduler, 1, 5, relogio);
    }

    private static Pedido pedido(long id, Pedido.Status status) {
        return new Pedido(id, new Cliente("9001", "Huguinho", "5199", "Rua A", "h@email.com"), "Rua A",
            AGORA, AGORA, List.of(), status, 5500, 550, 0, 6050);
    }

    private void executaProximaTarefa() {
        tarefasAgendadas.poll().run();
    }

    @Test
    void ct1_chegadaGravaAguardandoEAgendaPreparo() {
        cozinha.chegadaDePedido(pedido(1, Pedido.Status.PAGO));

        verify(pedidosRepository).atualizaStatus(1, Pedido.Status.AGUARDANDO, AGORA);
        assertThat(tarefasAgendadas).hasSize(1);
        assertThat(atrasosAgendados).containsExactly(1L);
        verify(pedidosRepository, never()).atualizaStatus(eq(1L), eq(Pedido.Status.PREPARACAO), any());
    }

    @Test
    void ct2_passaPelosStatusNaOrdemEVaiParaAEntrega() {
        cozinha.chegadaDePedido(pedido(1, Pedido.Status.PAGO));
        executaProximaTarefa(); // inicio do preparo
        executaProximaTarefa(); // pedido pronto

        InOrder ordem = inOrder(pedidosRepository, entregaService);
        ordem.verify(pedidosRepository).atualizaStatus(1, Pedido.Status.AGUARDANDO, AGORA);
        ordem.verify(pedidosRepository).atualizaStatus(1, Pedido.Status.PREPARACAO, AGORA);
        ordem.verify(pedidosRepository).atualizaStatus(1, Pedido.Status.PRONTO, AGORA);
        ordem.verify(entregaService).chegadaDePedido(any(Pedido.class));
        assertThat(atrasosAgendados).containsExactly(1L, 5L);
        assertThat(tarefasAgendadas).isEmpty();
    }

    @Test
    void ct3_doisPedidosSaoPreparadosUmDeCadaVez() {
        cozinha.chegadaDePedido(pedido(1, Pedido.Status.PAGO));
        cozinha.chegadaDePedido(pedido(2, Pedido.Status.PAGO));
        assertThat(tarefasAgendadas).hasSize(1); // so o pedido 1 tem preparo agendado

        executaProximaTarefa(); // PREPARACAO 1
        executaProximaTarefa(); // PRONTO 1 e agenda o preparo do 2
        executaProximaTarefa(); // PREPARACAO 2
        executaProximaTarefa(); // PRONTO 2

        InOrder ordem = inOrder(pedidosRepository, entregaService);
        ordem.verify(pedidosRepository).atualizaStatus(1, Pedido.Status.AGUARDANDO, AGORA);
        ordem.verify(pedidosRepository).atualizaStatus(2, Pedido.Status.AGUARDANDO, AGORA);
        ordem.verify(pedidosRepository).atualizaStatus(1, Pedido.Status.PREPARACAO, AGORA);
        ordem.verify(pedidosRepository).atualizaStatus(1, Pedido.Status.PRONTO, AGORA);
        ordem.verify(entregaService).chegadaDePedido(any(Pedido.class));
        ordem.verify(pedidosRepository).atualizaStatus(2, Pedido.Status.PREPARACAO, AGORA);
        ordem.verify(pedidosRepository).atualizaStatus(2, Pedido.Status.PRONTO, AGORA);
        ordem.verify(entregaService).chegadaDePedido(any(Pedido.class));
        assertThat(tarefasAgendadas).isEmpty();
    }

    @Test
    void ct4_pedidoQueSumiuNaoVaiParaAEntrega() {
        when(pedidosRepository.atualizaStatus(1, Pedido.Status.PRONTO, AGORA)).thenReturn(null);
        cozinha.chegadaDePedido(pedido(1, Pedido.Status.PAGO));
        cozinha.chegadaDePedido(pedido(2, Pedido.Status.PAGO));

        executaProximaTarefa(); // PREPARACAO 1
        executaProximaTarefa(); // PRONTO 1 (repositorio devolve null)

        verifyNoInteractions(entregaService);
        assertThat(tarefasAgendadas).hasSize(1); // o preparo do pedido 2 foi agendado mesmo assim
    }
}
