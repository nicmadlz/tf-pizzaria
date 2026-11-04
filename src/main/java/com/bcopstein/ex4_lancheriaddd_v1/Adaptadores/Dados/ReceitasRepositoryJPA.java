package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.ReceitaJpa;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.ReceitaJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ReceitasRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Receita;

@Repository
@Transactional(readOnly = true)
public class ReceitasRepositoryJPA implements ReceitasRepository {
    private ReceitaJpaRepository receitaJpaRepository;

    public ReceitasRepositoryJPA(ReceitaJpaRepository receitaJpaRepository) {
        this.receitaJpaRepository = receitaJpaRepository;
    }

    @Override
    public Receita recuperaReceita(long id) {
        return receitaJpaRepository.findById(id).map(ReceitaJpa::paraDominio).orElse(null);
    }
}
