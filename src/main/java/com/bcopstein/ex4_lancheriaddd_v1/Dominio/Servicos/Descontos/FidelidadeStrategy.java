package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos;

import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.CalculoPercentual;

@Component
public class FidelidadeStrategy implements DescontoStrategy {
    public static final String CODIGO = "FidelidadePadrao";
    public static final int LIMITE_PEDIDOS = 3;
    public static final int PERCENTUAL = 7;

    @Override
    public String getCodigo() {
        return CODIGO;
    }

    @Override
    public String getDescricao() {
        return "7% para clientes com mais de 3 pedidos nos ultimos 20 dias";
    }

    @Override
    public double calcular(double valorItens, int pedidosRecentes) {
        if (pedidosRecentes > LIMITE_PEDIDOS) {
            return CalculoPercentual.aplicar(valorItens, PERCENTUAL);
        }
        return 0;
    }
}
