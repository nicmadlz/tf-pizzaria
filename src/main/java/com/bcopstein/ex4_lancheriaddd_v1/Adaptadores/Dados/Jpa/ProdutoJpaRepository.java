package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProdutoJpaRepository extends JpaRepository<ProdutoJpa, Long> {
    @Query("select p from CardapioJpa c join c.produtos p where c.id = :cardapioId")
    List<ProdutoJpa> findByCardapioId(@Param("cardapioId") long cardapioId);
}
