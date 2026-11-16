package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

import jakarta.annotation.PreDestroy;

// Cozinha simulada: prepara um pedido por vez. Cada mudanca de status e gravada no banco (com data/hora).
// Fluxo: chegada -> AGUARDANDO (na fila) -> PREPARACAO -> PRONTO -> encaminha para a entrega.
@Service
public class CozinhaService implements ICozinhaService {
    private final PedidosRepository pedidosRepository;
    private final IEntregaService entregaService;
    private final ScheduledExecutorService scheduler;
    private final long tempoEsperaSegundos;
    private final long tempoPreparoSegundos;
    private final Clock clock;

    private final Queue<Pedido> filaEntrada = new LinkedList<>();
    private Pedido emPreparacao;
    private boolean ocupada;

    @Autowired
    public CozinhaService(PedidosRepository pedidosRepository, IEntregaService entregaService,
            @Value("${pizzaria.cozinha.tempo-espera-segundos:1}") long tempoEsperaSegundos,
            @Value("${pizzaria.cozinha.tempo-preparo-segundos:5}") long tempoPreparoSegundos) {
        this(pedidosRepository, entregaService, Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "cozinha");
                t.setDaemon(true);
                return t;
            }), tempoEsperaSegundos, tempoPreparoSegundos, Clock.systemDefaultZone());
    }

    // Usado nos testes para injetar o agendador e o relogio
    CozinhaService(PedidosRepository pedidosRepository, IEntregaService entregaService,
            ScheduledExecutorService scheduler, long tempoEsperaSegundos, long tempoPreparoSegundos, Clock clock) {
        this.pedidosRepository = pedidosRepository;
        this.entregaService = entregaService;
        this.scheduler = scheduler;
        this.tempoEsperaSegundos = tempoEsperaSegundos;
        this.tempoPreparoSegundos = tempoPreparoSegundos;
        this.clock = clock;
    }

    @Override
    public synchronized void chegadaDePedido(Pedido p) {
        registra(p, Pedido.Status.AGUARDANDO);
        filaEntrada.add(p);
        System.out.println("Pedido na fila da cozinha: " + p.getId());
        if (!ocupada) {
            proximoDaFila();
        }
    }

    // Retira o proximo pedido da fila e agenda o inicio do preparo
    private void proximoDaFila() {
        Pedido proximo = filaEntrada.poll();
        ocupada = proximo != null;
        if (proximo != null) {
            scheduler.schedule(() -> colocaEmPreparacao(proximo), tempoEsperaSegundos, TimeUnit.SECONDS);
        }
    }

    private synchronized void colocaEmPreparacao(Pedido pedido) {
        emPreparacao = pedido;
        registra(pedido, Pedido.Status.PREPARACAO);
        System.out.println("Pedido em preparacao: " + pedido.getId());
        scheduler.schedule(this::pedidoPronto, tempoPreparoSegundos, TimeUnit.SECONDS);
    }

    @Override
    public synchronized void pedidoPronto() {
        Pedido pronto = registra(emPreparacao, Pedido.Status.PRONTO);
        System.out.println("Pedido pronto, encaminhado para a entrega: " + emPreparacao.getId());
        emPreparacao = null;
        if (pronto != null) {
            entregaService.chegadaDePedido(pronto);
        }
        proximoDaFila();
    }

    // Grava a mudanca no banco; devolve o pedido atualizado (null se nao existe ou se deu erro)
    private Pedido registra(Pedido pedido, Pedido.Status status) {
        try {
            return pedidosRepository.atualizaStatus(pedido.getId(), status, LocalDateTime.now(clock));
        } catch (RuntimeException e) {
            System.out.println("Erro ao registrar " + status + " do pedido " + pedido.getId() + ": " + e.getMessage());
            return null;
        }
    }

    @PreDestroy
    public void encerra() {
        scheduler.shutdownNow();
    }
}
