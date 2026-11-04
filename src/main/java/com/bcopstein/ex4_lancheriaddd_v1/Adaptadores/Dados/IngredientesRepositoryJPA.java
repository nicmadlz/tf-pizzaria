package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.IngredienteJpa;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.IngredienteJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.IngredientesRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Ingrediente;

@Repository
@Transactional(readOnly = true)
public class IngredientesRepositoryJPA implements IngredientesRepository {
    private IngredienteJpaRepository ingredienteJpaRepository;

    public IngredientesRepositoryJPA(IngredienteJpaRepository ingredienteJpaRepository) {
        this.ingredienteJpaRepository = ingredienteJpaRepository;
    }

    @Override
    public List<Ingrediente> recuperaTodos() {
        return ingredienteJpaRepository.findAll().stream().map(IngredienteJpa::paraDominio).toList();
    }

    @Override
    public List<Ingrediente> recuperaIngredientesReceita(long id) {
        return ingredienteJpaRepository.findByReceitaId(id).stream().map(IngredienteJpa::paraDominio).toList();
    }
}
