package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters;

import java.time.LocalDateTime;
import java.util.List;

public record StatusPedidoPresenter(long id, String status, List<Registro> historico) {
    public record Registro(String status, LocalDateTime dataHora) {}
}
