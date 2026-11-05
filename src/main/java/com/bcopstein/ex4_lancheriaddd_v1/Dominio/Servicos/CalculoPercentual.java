package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

public final class CalculoPercentual {
    private CalculoPercentual() {
    }

    public static double aplicar(double valor, double percentual) {
        return Math.round(valor * percentual / 100.0);
    }
}
