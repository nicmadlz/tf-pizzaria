package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos;

import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.CalculoPercentual;

@Component
public class ImpostoEscalonadoStrategy implements ImpostoStrategy {
    public static final String LEI = "LEI-20000";
    public static final double LIMITE_FAIXA = 10000;
    public static final int PERCENTUAL_ATE_LIMITE = 8;
    public static final int PERCENTUAL_ACIMA_LIMITE = 12;

    @Override
    public String getLei() {
        return LEI;
    }

    @Override
    public double calcular(double valorItens) {
        if (valorItens <= LIMITE_FAIXA) {
            return CalculoPercentual.aplicar(valorItens, PERCENTUAL_ATE_LIMITE);
        }
        return CalculoPercentual.aplicar(valorItens, PERCENTUAL_ACIMA_LIMITE);
    }
}
