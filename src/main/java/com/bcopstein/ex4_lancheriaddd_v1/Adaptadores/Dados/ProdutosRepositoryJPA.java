package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.ProdutoJpa;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.ProdutoJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ProdutosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;

@Repository
@Transactional(readOnly = true)
public class ProdutosRepositoryJPA implements ProdutosRepository {
    private ProdutoJpaRepository produtoJpaRepository;

    public ProdutosRepositoryJPA(ProdutoJpaRepository produtoJpaRepository) {
        this.produtoJpaRepository = produtoJpaRepository;
    }

    @Override
    public List<Produto> recuperaProdutosCardapio(long id) {
        return produtoJpaRepository.findByCardapioId(id).stream().map(ProdutoJpa::paraDominio).toList();
    }

    @Override
    public Produto recuperaProdutoPorid(long id) {
        return produtoJpaRepository.findById(id).map(ProdutoJpa::paraDominio).orElse(null);
    }
}
