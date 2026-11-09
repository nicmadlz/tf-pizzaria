package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoJpaRepository extends JpaRepository<PedidoJpa, Long> {
    @Query("select count(p) from PedidoJpa p where p.cliente.cpf = :cpf and p.dataHoraSubmissao >= :desde")
    long contaPorClienteDesde(@Param("cpf") String cpf, @Param("desde") LocalDateTime desde);
}
