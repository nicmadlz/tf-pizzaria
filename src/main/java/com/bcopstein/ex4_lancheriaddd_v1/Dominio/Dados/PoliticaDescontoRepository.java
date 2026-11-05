package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados;

public interface PoliticaDescontoRepository {
    String recuperaCodigoCorrente();
    void definirCodigoCorrente(String codigo);
}
