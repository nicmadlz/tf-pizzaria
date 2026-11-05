package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses;

import java.util.List;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.PoliticaDesconto;

public record PoliticasDescontoResponse(List<PoliticaDesconto> politicas, String codigoCorrente) {
}
