package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.EstoqueRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Ingrediente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;

@Service
public class EstoqueService implements IEstoqueService {
    private final EstoqueRepository estoqueRepository;

    @Autowired
    public EstoqueService(EstoqueRepository estoqueRepository) {
        this.estoqueRepository = estoqueRepository;
    }

    // Cada ingrediente da receita consome uma porcao por unidade do produto.
    // A demanda e somada entre todos os itens do pedido antes de comparar com o estoque.
    @Override
    public List<Produto> produtosIndisponiveis(List<ItemPedido> itens) {
        Map<Long, Integer> demanda = new HashMap<>();
        for (ItemPedido item : itens) {
            for (Ingrediente ingrediente : item.getItem().getReceita().getIngredientes()) {
                demanda.merge(ingrediente.getId(), item.getQuantidade(), Integer::sum);
            }
        }
        Map<Long, Integer> estoque = new HashMap<>();
        demanda.keySet().forEach(id -> estoque.put(id, estoqueRepository.quantidadeDisponivel(id)));

        return itens.stream()
            .map(ItemPedido::getItem)
            .filter(produto -> produto.getReceita().getIngredientes().stream()
                .anyMatch(ing -> demanda.get(ing.getId()) > estoque.get(ing.getId())))
            .distinct()
            .toList();
    }
}
