package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemEstoqueJpaRepository extends JpaRepository<ItemEstoqueJpa, Long> {
    @Query("select coalesce(sum(i.quantidade), 0) from ItemEstoqueJpa i where i.ingrediente.id = :ingredienteId")
    long somaQuantidadePorIngrediente(@Param("ingredienteId") long ingredienteId);
}
