package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters.PoliticaDescontoPresenter;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.DefinirPoliticaDescontoCorrenteUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.ListarPoliticasDescontoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.PoliticasDescontoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.PoliticaDesconto;

@RestController
@RequestMapping("/desconto")
public class DescontoController {
    private ListarPoliticasDescontoUC listarPoliticasDescontoUC;
    private DefinirPoliticaDescontoCorrenteUC definirPoliticaDescontoCorrenteUC;

    public DescontoController(ListarPoliticasDescontoUC listarPoliticasDescontoUC,
                              DefinirPoliticaDescontoCorrenteUC definirPoliticaDescontoCorrenteUC) {
        this.listarPoliticasDescontoUC = listarPoliticasDescontoUC;
        this.definirPoliticaDescontoCorrenteUC = definirPoliticaDescontoCorrenteUC;
    }

    //UC3 - Mostrar as políticas de concorrente
    @GetMapping("/politicas")
    @CrossOrigin("*")
    public List<PoliticaDescontoPresenter> listarPoliticas() {
        PoliticasDescontoResponse response = listarPoliticasDescontoUC.run();
        return response.politicas().stream()
            .map(p -> new PoliticaDescontoPresenter(p.codigo(), p.descricao(), p.codigo().equals(response.codigoCorrente())))
            .toList();
    }

    //UC4 - Definir política de concorrente 
    @PutMapping("/corrente/{codigo}")
    @CrossOrigin("*")
    public PoliticaDescontoPresenter definirPoliticaCorrente(@PathVariable(value = "codigo") String codigo) {
        try {
            PoliticaDesconto politica = definirPoliticaDescontoCorrenteUC.run(codigo);
            return new PoliticaDescontoPresenter(politica.codigo(), politica.descricao(), true);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}
