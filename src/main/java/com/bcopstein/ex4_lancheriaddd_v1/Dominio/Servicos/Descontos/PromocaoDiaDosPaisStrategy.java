package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos;

import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.CalculoPercentual;

@Component
public class PromocaoDiaDosPaisStrategy implements DescontoStrategy {
    public static final String CODIGO = "PromocaoDiaDosPais";
    public static final double VALOR_MINIMO = 10000;
    public static final int PERCENTUAL = 15;

    @Override
    public String getCodigo() {
        return CODIGO;
    }

    @Override
    public String getDescricao() {
        return "15% para pedidos com itens a partir de R$ 100,00";
    }

    @Override
    public double calcular(double valorItens, int pedidosRecentes) {
        if (valorItens >= VALOR_MINIMO) {
            return CalculoPercentual.aplicar(valorItens, PERCENTUAL);
        }
        return 0;
    }
}
