package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters;

import java.time.LocalDateTime;

public record PagamentoPedidoPresenter(long id, String status, LocalDateTime dataHoraPagamento, String mensagem) {
}
