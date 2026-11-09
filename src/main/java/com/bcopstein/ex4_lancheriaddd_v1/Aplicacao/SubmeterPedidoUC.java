package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.SubmeterPedidoRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.SubmeterPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ClientesRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ProdutosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.IEstoqueService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.IPedidoService;

@Component
public class SubmeterPedidoUC {
    private final ClientesRepository clientesRepository;
    private final ProdutosRepository produtosRepository;
    private final IPedidoService pedidoService;
    private final IEstoqueService estoqueService;

    @Autowired
    public SubmeterPedidoUC(ClientesRepository clientesRepository, ProdutosRepository produtosRepository,
                            IPedidoService pedidoService, IEstoqueService estoqueService) {
        this.clientesRepository = clientesRepository;
        this.produtosRepository = produtosRepository;
        this.pedidoService = pedidoService;
        this.estoqueService = estoqueService;
    }

    public SubmeterPedidoResponse run(SubmeterPedidoRequest request) {
        Cliente cliente = clientesRepository.recuperaPorCpf(request.cpf());
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente inexistente: " + request.cpf());
        }
        List<ItemPedido> itens = new ArrayList<>();
        if (request.itens() != null) {
            for (SubmeterPedidoRequest.Item solicitado : request.itens()) {
                Produto produto = produtosRepository.recuperaProdutoPorid(solicitado.produtoId());
                if (produto == null) {
                    throw new IllegalArgumentException("Produto inexistente: " + solicitado.produtoId());
                }
                itens.add(new ItemPedido(produto, solicitado.quantidade()));
            }
        }
        Pedido novo = pedidoService.criaPedidoNovo(cliente, request.enderecoEntrega(), itens);

        List<Produto> indisponiveis = estoqueService.produtosIndisponiveis(novo.getItens());
        if (!indisponiveis.isEmpty()) {
            return new SubmeterPedidoResponse(novo, indisponiveis);
        }
        return new SubmeterPedidoResponse(pedidoService.aprova(novo), List.of());
    }
}
