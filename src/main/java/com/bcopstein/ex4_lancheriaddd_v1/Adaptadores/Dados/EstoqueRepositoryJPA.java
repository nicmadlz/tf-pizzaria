package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.ItemEstoqueJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.EstoqueRepository;

@Repository
@Transactional(readOnly = true)
public class EstoqueRepositoryJPA implements EstoqueRepository {
    private ItemEstoqueJpaRepository itemEstoqueJpaRepository;

    public EstoqueRepositoryJPA(ItemEstoqueJpaRepository itemEstoqueJpaRepository) {
        this.itemEstoqueJpaRepository = itemEstoqueJpaRepository;
    }

    @Override
    public int quantidadeDisponivel(long idIngrediente) {
        return (int) itemEstoqueJpaRepository.somaQuantidadePorIngrediente(idIngrediente);
    }
}
