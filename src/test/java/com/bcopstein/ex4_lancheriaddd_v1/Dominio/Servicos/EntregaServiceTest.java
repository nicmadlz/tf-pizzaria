package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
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
 * Casos de teste unitarios do setor de entregas simulado (UC9). O repositorio e um mock; o agendador
 * tambem e um mock que so guarda as tarefas, e o teste as executa na ordem ("avanca o tempo"),
 * sem esperar tempo real. Relogio fixo em 2026-11-11 20:00; atribuicao 1 s e entrega 5 s.
 *
 *   CT1: na chegada o pedido entra na fila e a saida com o entregador e agendada para daqui a 1 s;
 *        nada e gravado ate o entregador sair
 *   CT2: o pedido passa por TRANSPORTE e depois ENTREGUE, nessa ordem, cada um gravado com data/hora;
 *        a entrega dura 5 s
 *   CT3: com um unico entregador e dois pedidos, o segundo so sai para TRANSPORTE depois que o
 *        primeiro e ENTREGUE (o entregador volta e pega o proximo da fila)
 *   CT4: com dois entregadores livres, dois pedidos saem para entrega ao mesmo tempo
 */
class EntregaServiceTest {
    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 11, 11, 20, 0);

    private PedidosRepository pedidosRepository;
    private ScheduledExecutorService scheduler;
    private final Queue<Runnable> tarefasAgendadas = new LinkedList<>();
    private final List<Long> atrasosAgendados = new ArrayList<>();
    private Clock relogio;

    @BeforeEach
    void preparar() {
        pedidosRepository = mock(PedidosRepository.class);
        scheduler = mock(ScheduledExecutorService.class);
        when(scheduler.schedule(any(Runnable.class), anyLong(), any(TimeUnit.class))).thenAnswer(inv -> {
            tarefasAgendadas.add(inv.getArgument(0));
            atrasosAgendados.add(inv.getArgument(1));
            return null;
        });
        relogio = Clock.fixed(AGORA.atZone(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
    }

    private EntregaService entregaCom(String... entregadores) {
        return new EntregaService(pedidosRepository, scheduler, 1, 5, List.of(entregadores), relogio);
    }

    private static Pedido pronto(long id) {
        return new Pedido(id, new Cliente("9001", "Huguinho", "5199", "Rua A", "h@email.com"), "Rua A",
            AGORA, AGORA, List.of(), Pedido.Status.PRONTO, 5500, 550, 0, 6050);
    }

    private void executaProximaTarefa() {
        tarefasAgendadas.poll().run();
    }

    @Test
    void ct1_chegadaAgendaSaidaDoEntregador() {
        entregaCom("Carlos").chegadaDePedido(pronto(1));

        assertThat(tarefasAgendadas).hasSize(1);
        assertThat(atrasosAgendados).containsExactly(1L);
        verifyNoInteractions(pedidosRepository);
    }

    @Test
    void ct2_passaPorTransporteEEntregue() {
        entregaCom("Carlos").chegadaDePedido(pronto(1));
        executaProximaTarefa(); // entregador sai
        executaProximaTarefa(); // pedido entregue

        InOrder ordem = inOrder(pedidosRepository);
        ordem.verify(pedidosRepository).atualizaStatus(1, Pedido.Status.TRANSPORTE, AGORA);
        ordem.verify(pedidosRepository).atualizaStatus(1, Pedido.Status.ENTREGUE, AGORA);
        assertThat(atrasosAgendados).containsExactly(1L, 5L);
        assertThat(tarefasAgendadas).isEmpty();
    }

    @Test
    void ct3_umEntregadorAtendeAFilaEmOrdem() {
        EntregaService entrega = entregaCom("Carlos");
        entrega.chegadaDePedido(pronto(1));
        entrega.chegadaDePedido(pronto(2));
        assertThat(tarefasAgendadas).hasSize(1); // so o pedido 1 tem entregador

        executaProximaTarefa(); // TRANSPORTE 1
        executaProximaTarefa(); // ENTREGUE 1 e Carlos pega o pedido 2
        executaProximaTarefa(); // TRANSPORTE 2
        executaProximaTarefa(); // ENTREGUE 2

        InOrder ordem = inOrder(pedidosRepository);
        ordem.verify(pedidosRepository).atualizaStatus(1, Pedido.Status.TRANSPORTE, AGORA);
        ordem.verify(pedidosRepository).atualizaStatus(1, Pedido.Status.ENTREGUE, AGORA);
        ordem.verify(pedidosRepository).atualizaStatus(2, Pedido.Status.TRANSPORTE, AGORA);
        ordem.verify(pedidosRepository).atualizaStatus(2, Pedido.Status.ENTREGUE, AGORA);
        assertThat(tarefasAgendadas).isEmpty();
    }

    @Test
    void ct4_doisEntregadoresSaemJuntos() {
        EntregaService entrega = entregaCom("Carlos", "Dora");
        entrega.chegadaDePedido(pronto(1));
        entrega.chegadaDePedido(pronto(2));
        assertThat(tarefasAgendadas).hasSize(2);

        executaProximaTarefa(); // TRANSPORTE 1
        executaProximaTarefa(); // TRANSPORTE 2

        InOrder ordem = inOrder(pedidosRepository);
        ordem.verify(pedidosRepository).atualizaStatus(1, Pedido.Status.TRANSPORTE, AGORA);
        ordem.verify(pedidosRepository).atualizaStatus(2, Pedido.Status.TRANSPORTE, AGORA);
    }
}
