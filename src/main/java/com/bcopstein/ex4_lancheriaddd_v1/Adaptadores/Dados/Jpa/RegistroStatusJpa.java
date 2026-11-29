package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa;

import java.time.LocalDateTime;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.RegistroStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Uma linha do historico de status de um pedido (a coluna pedido_id e definida em PedidoJpa)
@Entity
@Table(name = "historicoStatusPedido")
public class RegistroStatusJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Pedido.Status status;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    protected RegistroStatusJpa() {
    }

    public RegistroStatusJpa(Pedido.Status status, LocalDateTime dataHora) {
        this.status = status;
        this.dataHora = dataHora;
    }

    public RegistroStatus paraDominio() {
        return new RegistroStatus(status, dataHora);
    }
}
