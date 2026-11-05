package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos;

import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.CalculoPercentual;

@Component
public class PromocaoVeraoStrategy implements DescontoStrategy {
    public static final String CODIGO = "PromocaoVerao";
    public static final int PERCENTUAL = 10;

    @Override
    public String getCodigo() {
        return CODIGO;
    }

    @Override
    public String getDescricao() {
        return "10% sobre o valor dos itens para todos os clientes";
    }

    @Override
    public double calcular(double valorItens, int pedidosRecentes) {
        return CalculoPercentual.aplicar(valorItens, PERCENTUAL);
    }
}
