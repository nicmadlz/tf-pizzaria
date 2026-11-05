package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos;

public interface DescontoStrategy {
    String getCodigo();
    String getDescricao();
    double calcular(double valorItens, int pedidosRecentes);
}
