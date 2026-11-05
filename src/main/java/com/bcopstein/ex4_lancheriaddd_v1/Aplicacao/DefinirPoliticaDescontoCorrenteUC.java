package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.PoliticaDesconto;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.IDescontoService;

@Component
public class DefinirPoliticaDescontoCorrenteUC {
    private IDescontoService descontoService;

    @Autowired
    public DefinirPoliticaDescontoCorrenteUC(IDescontoService descontoService) {
        this.descontoService = descontoService;
    }

    public PoliticaDesconto run(String codigo) {
        return descontoService.definirPoliticaCorrente(codigo);
    }
}
