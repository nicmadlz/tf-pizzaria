package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;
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

// Setor de entregas simulado: fila de pedidos prontos e um grupo de entregadores.
// Fluxo: chegada (fila) -> entregador atribuido -> TRANSPORTE -> ENTREGUE (entregador volta a ficar livre).
// Cada mudanca de status e gravada no banco (com data/hora).
@Service
public class EntregaService implements IEntregaService {
    private final PedidosRepository pedidosRepository;
    private final ScheduledExecutorService scheduler;
    private final long tempoAtribuicaoSegundos;
    private final long tempoEntregaSegundos;
    private final Clock clock;

    private final Queue<Pedido> filaEntregas = new LinkedList<>();
    private final Queue<String> entregadoresLivres;

    @Autowired
    public EntregaService(PedidosRepository pedidosRepository,
            @Value("${pizzaria.entrega.tempo-atribuicao-segundos:1}") long tempoAtribuicaoSegundos,
            @Value("${pizzaria.entrega.tempo-entrega-segundos:5}") long tempoEntregaSegundos,
            @Value("${pizzaria.entrega.entregadores:Carlos,Dora}") List<String> entregadores) {
        this(pedidosRepository, Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "entrega");
                t.setDaemon(true);
                return t;
            }), tempoAtribuicaoSegundos, tempoEntregaSegundos, entregadores, Clock.systemDefaultZone());
    }

    // Usado nos testes para injetar o agendador e o relogio
    EntregaService(PedidosRepository pedidosRepository, ScheduledExecutorService scheduler,
            long tempoAtribuicaoSegundos, long tempoEntregaSegundos, List<String> entregadores, Clock clock) {
        this.pedidosRepository = pedidosRepository;
        this.scheduler = scheduler;
        this.tempoAtribuicaoSegundos = tempoAtribuicaoSegundos;
        this.tempoEntregaSegundos = tempoEntregaSegundos;
        this.entregadoresLivres = new LinkedList<>(entregadores);
        this.clock = clock;
    }

    @Override
    public synchronized void chegadaDePedido(Pedido p) {
        filaEntregas.add(p);
        System.out.println("Pedido na fila de entregas: " + p.getId());
        despacha();
    }

    // Enquanto houver pedido na fila e entregador livre, atribui um ao outro
    private void despacha() {
        while (!filaEntregas.isEmpty() && !entregadoresLivres.isEmpty()) {
            Pedido pedido = filaEntregas.poll();
            String entregador = entregadoresLivres.poll();
            scheduler.schedule(() -> saiParaEntrega(pedido, entregador), tempoAtribuicaoSegundos, TimeUnit.SECONDS);
        }
    }

    private synchronized void saiParaEntrega(Pedido pedido, String entregador) {
        registra(pedido, Pedido.Status.TRANSPORTE);
        System.out.println("Pedido " + pedido.getId() + " em transporte com " + entregador);
        scheduler.schedule(() -> pedidoEntregue(pedido, entregador), tempoEntregaSegundos, TimeUnit.SECONDS);
    }

    private synchronized void pedidoEntregue(Pedido pedido, String entregador) {
        registra(pedido, Pedido.Status.ENTREGUE);
        System.out.println("Pedido " + pedido.getId() + " entregue por " + entregador);
        entregadoresLivres.add(entregador);
        despacha();
    }

    private void registra(Pedido pedido, Pedido.Status status) {
        try {
            pedidosRepository.atualizaStatus(pedido.getId(), status, LocalDateTime.now(clock));
        } catch (RuntimeException e) {
            System.out.println("Erro ao registrar " + status + " do pedido " + pedido.getId() + ": " + e.getMessage());
        }
    }

    @PreDestroy
    public void encerra() {
        scheduler.shutdownNow();
    }
}
