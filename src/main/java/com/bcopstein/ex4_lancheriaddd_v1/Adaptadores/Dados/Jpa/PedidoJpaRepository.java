package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

public interface PedidoJpaRepository extends JpaRepository<PedidoJpa, Long> {
    @Query("select count(p) from PedidoJpa p where p.cliente.cpf = :cpf and p.dataHoraSubmissao >= :desde")
    long contaPorClienteDesde(@Param("cpf") String cpf, @Param("desde") LocalDateTime desde);

    // Usa o historico de status: a data que conta e a do registro em que o pedido ficou com esse status
    @Query("select distinct p from PedidoJpa p join p.historico h where p.cliente.cpf = :cpf"
         + " and p.status = :status and h.status = :status and h.dataHora between :de and :ate order by p.id")
    List<PedidoJpa> buscaPorClienteStatusEPeriodo(@Param("cpf") String cpf, @Param("status") Pedido.Status status,
                                                  @Param("de") LocalDateTime de, @Param("ate") LocalDateTime ate);
}
