package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.PoliticasDescontoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.IDescontoService;

@Component
public class ListarPoliticasDescontoUC {
    private IDescontoService descontoService;

    @Autowired
    public ListarPoliticasDescontoUC(IDescontoService descontoService) {
        this.descontoService = descontoService;
    }

    public PoliticasDescontoResponse run() {
        return new PoliticasDescontoResponse(
            descontoService.listarPoliticas(),
            descontoService.recuperaPoliticaCorrente().codigo());
    }
}
