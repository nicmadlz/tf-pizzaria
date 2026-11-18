package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades;

import java.time.LocalDateTime;

// Uma mudanca de estado do pedido: qual status ele assumiu e quando
public record RegistroStatus(Pedido.Status status, LocalDateTime dataHora) {
}
