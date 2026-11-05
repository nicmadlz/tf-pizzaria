package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.util.List;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.PoliticaDesconto;

public interface IDescontoService {
    List<PoliticaDesconto> listarPoliticas();
    PoliticaDesconto recuperaPoliticaCorrente();
    PoliticaDesconto definirPoliticaCorrente(String codigo);
    double calcularDesconto(double valorItens, int pedidosRecentes);
}
