package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses;

import java.time.LocalDateTime;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

public record PagarPedidoResponse(long id, Pedido.Status status, LocalDateTime dataHoraPagamento) {
}
