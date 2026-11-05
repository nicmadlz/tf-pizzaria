package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos;

import org.springframework.stereotype.Component;

@Component
public class SemDescontoStrategy implements DescontoStrategy {
    public static final String CODIGO = "SemDesconto";

    @Override
    public String getCodigo() {
        return CODIGO;
    }

    @Override
    public String getDescricao() {
        return "Nenhum desconto e aplicado";
    }

    @Override
    public double calcular(double valorItens, int pedidosRecentes) {
        return 0;
    }
}
