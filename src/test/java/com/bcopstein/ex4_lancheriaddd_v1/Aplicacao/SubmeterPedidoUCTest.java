package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.SubmeterPedidoRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.SubmeterPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ClientesRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.EstoqueRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ProdutosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Ingrediente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Receita;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.EstoqueService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.IDescontoService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.IImpostoService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.PedidoService;

/*
 * Casos de teste do caso de uso UC6 - Submeter pedido para aprovacao
 * (servicos de pedido e estoque reais; repositorios, desconto e imposto simulados).
 * Produto 1 (5000) usa os ingredientes 1 e 2; produto 2 (4000) usa somente o ingrediente 1.
 *
 *   CT1: estoque suficiente -> pedido APROVADO, salvo, com valor 10000, desconto 700, imposto 1000
 *        e valor cobrado 10300 (produto 1 x2, 4 pedidos recentes)
 *   CT2: estoque insuficiente -> pedido negado (status NOVO), itens indisponiveis listados, nada salvo
 *   CT3: a demanda de ingredientes e somada entre itens (produtos 1 e 2 x1, ingrediente 1 com 1 porcao):
 *        os dois produtos ficam indisponiveis
 *   CT4: somente o produto sem ingredientes suficientes e listado (ingrediente 2 zerado -> so o produto 1)
 *   CT5: cliente inexistente lanca IllegalArgumentException e nada e salvo
 *   CT6: produto inexistente lanca IllegalArgumentException
 *   CT7: quantidade zero lanca IllegalArgumentException
 *   CT8: pedido sem itens lanca IllegalArgumentException
 *   CT9: endereco de entrega em branco lanca IllegalArgumentException
 *   CT10: os pedidos recentes sao contados a partir de 20 dias antes da submissao
 */
class SubmeterPedidoUCTest {
    private static final String CPF = "9001";

    private ClientesRepository clientesRepository;
    private ProdutosRepository produtosRepository;
    private EstoqueRepository estoqueRepository;
    private PedidosRepository pedidosRepository;
    private IDescontoService descontoService;
    private IImpostoService impostoService;
    private SubmeterPedidoUC uc;

    private Produto produto1;
    private Produto produto2;

    @BeforeEach
    void preparar() {
        Ingrediente ing1 = new Ingrediente(1, "Disco");
        Ingrediente ing2 = new Ingrediente(2, "Queijo");
        produto1 = new Produto(1, "Pizza A", new Receita(1, "A", List.of(ing1, ing2)), 5000);
        produto2 = new Produto(2, "Pizza B", new Receita(2, "B", List.of(ing1)), 4000);

        clientesRepository = mock(ClientesRepository.class);
        produtosRepository = mock(ProdutosRepository.class);
        estoqueRepository = mock(EstoqueRepository.class);
        pedidosRepository = mock(PedidosRepository.class);
        descontoService = mock(IDescontoService.class);
        impostoService = mock(IImpostoService.class);

        when(clientesRepository.recuperaPorCpf(CPF))
            .thenReturn(new Cliente(CPF, "Huguinho", "5199", "Rua A", "h@email.com"));
        when(produtosRepository.recuperaProdutoPorid(1)).thenReturn(produto1);
        when(produtosRepository.recuperaProdutoPorid(2)).thenReturn(produto2);
        when(estoqueRepository.quantidadeDisponivel(anyLong())).thenReturn(10);
        when(descontoService.calcularDesconto(anyDouble(), anyInt())).thenReturn(0.0);
        when(impostoService.calcularImposto(anyDouble())).thenReturn(0.0);
        when(pedidosRepository.salva(any())).thenAnswer(inv -> {
            Pedido p = inv.getArgument(0);
            return new Pedido(10, p.getCliente(), p.getEnderecoEntrega(), p.getDataHoraSubmissao(), null,
                p.getItens(), p.getStatus(), p.getValor(), p.getImpostos(), p.getDesconto(), p.getValorCobrado());
        });

        uc = new SubmeterPedidoUC(clientesRepository, produtosRepository,
            new PedidoService(pedidosRepository, descontoService, impostoService),
            new EstoqueService(estoqueRepository));
    }

    private SubmeterPedidoRequest pedido(SubmeterPedidoRequest.Item... itens) {
        return new SubmeterPedidoRequest(CPF, "Rua das Flores, 100", List.of(itens));
    }

    @Test
    void ct1_estoqueSuficienteAprovaECalculaValores() {
        when(pedidosRepository.contaPedidosDesde(eq(CPF), any())).thenReturn(4);
        when(descontoService.calcularDesconto(10000.0, 4)).thenReturn(700.0);
        when(impostoService.calcularImposto(10000.0)).thenReturn(1000.0);

        SubmeterPedidoResponse response = uc.run(pedido(new SubmeterPedidoRequest.Item(1, 2)));

        assertThat(response.aprovado()).isTrue();
        Pedido p = response.pedido();
        assertThat(p.getId()).isEqualTo(10);
        assertThat(p.getStatus()).isEqualTo(Pedido.Status.APROVADO);
        assertThat(p.getValor()).isEqualTo(10000.0);
        assertThat(p.getDesconto()).isEqualTo(700.0);
        assertThat(p.getImpostos()).isEqualTo(1000.0);
        assertThat(p.getValorCobrado()).isEqualTo(10300.0);
        verify(pedidosRepository).salva(any());
    }

    @Test
    void ct2_estoqueInsuficienteNegaOPedido() {
        when(estoqueRepository.quantidadeDisponivel(2)).thenReturn(1);

        SubmeterPedidoResponse response = uc.run(pedido(new SubmeterPedidoRequest.Item(1, 2)));

        assertThat(response.aprovado()).isFalse();
        assertThat(response.itensIndisponiveis()).containsExactly(produto1);
        assertThat(response.pedido().getStatus()).isEqualTo(Pedido.Status.NOVO);
        verify(pedidosRepository, never()).salva(any());
    }

    @Test
    void ct3_demandaDeIngredientesESomadaEntreItens() {
        when(estoqueRepository.quantidadeDisponivel(1)).thenReturn(1);

        SubmeterPedidoResponse response = uc.run(
            pedido(new SubmeterPedidoRequest.Item(1, 1), new SubmeterPedidoRequest.Item(2, 1)));

        assertThat(response.aprovado()).isFalse();
        assertThat(response.itensIndisponiveis()).containsExactlyInAnyOrder(produto1, produto2);
    }

    @Test
    void ct4_listaSomenteOsProdutosSemIngredientes() {
        when(estoqueRepository.quantidadeDisponivel(2)).thenReturn(0);

        SubmeterPedidoResponse response = uc.run(
            pedido(new SubmeterPedidoRequest.Item(1, 1), new SubmeterPedidoRequest.Item(2, 1)));

        assertThat(response.itensIndisponiveis()).containsExactly(produto1);
    }

    @Test
    void ct5_clienteInexistenteLancaExcecao() {
        when(clientesRepository.recuperaPorCpf("0000")).thenReturn(null);

        assertThatThrownBy(() -> uc.run(
            new SubmeterPedidoRequest("0000", "Rua A", List.of(new SubmeterPedidoRequest.Item(1, 1)))))
            .isInstanceOf(IllegalArgumentException.class);
        verify(pedidosRepository, never()).salva(any());
    }

    @Test
    void ct6_produtoInexistenteLancaExcecao() {
        assertThatThrownBy(() -> uc.run(pedido(new SubmeterPedidoRequest.Item(99, 1))))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void ct7_quantidadeZeroLancaExcecao() {
        assertThatThrownBy(() -> uc.run(pedido(new SubmeterPedidoRequest.Item(1, 0))))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void ct8_pedidoSemItensLancaExcecao() {
        assertThatThrownBy(() -> uc.run(pedido()))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void ct9_enderecoEmBrancoLancaExcecao() {
        assertThatThrownBy(() -> uc.run(
            new SubmeterPedidoRequest(CPF, "  ", List.of(new SubmeterPedidoRequest.Item(1, 1)))))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void ct10_pedidosRecentesContadosNosUltimos20Dias() {
        SubmeterPedidoResponse response = uc.run(pedido(new SubmeterPedidoRequest.Item(1, 1)));

        ArgumentCaptor<LocalDateTime> desde = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(pedidosRepository).contaPedidosDesde(eq(CPF), desde.capture());
        assertThat(desde.getValue()).isEqualTo(response.pedido().getDataHoraSubmissao().minusDays(20));
    }
}
