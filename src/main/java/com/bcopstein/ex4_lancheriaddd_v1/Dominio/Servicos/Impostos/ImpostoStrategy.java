package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos;

public interface ImpostoStrategy {
    String getLei();
    double calcular(double valorItens);
}
