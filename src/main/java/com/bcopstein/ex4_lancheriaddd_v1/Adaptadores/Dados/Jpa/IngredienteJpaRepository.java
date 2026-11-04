package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IngredienteJpaRepository extends JpaRepository<IngredienteJpa, Long> {
    @Query("select i from ReceitaJpa r join r.ingredientes i where r.id = :receitaId")
    List<IngredienteJpa> findByReceitaId(@Param("receitaId") long receitaId);
}
