package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos;

import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.CalculoPercentual;

@Component
public class ImpostoUnicoStrategy implements ImpostoStrategy {
    public static final String LEI = "LEI-10000";
    public static final int PERCENTUAL = 10;

    @Override
    public String getLei() {
        return LEI;
    }

    @Override
    public double calcular(double valorItens) {
        return CalculoPercentual.aplicar(valorItens, PERCENTUAL);
    }
}
