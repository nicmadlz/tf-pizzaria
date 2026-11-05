package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.PoliticaDescontoCorrenteJpa;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.PoliticaDescontoCorrenteJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PoliticaDescontoRepository;

@Repository
@Transactional(readOnly = true)
public class PoliticaDescontoRepositoryJPA implements PoliticaDescontoRepository {
    private PoliticaDescontoCorrenteJpaRepository politicaDescontoCorrenteJpaRepository;

    public PoliticaDescontoRepositoryJPA(PoliticaDescontoCorrenteJpaRepository politicaDescontoCorrenteJpaRepository) {
        this.politicaDescontoCorrenteJpaRepository = politicaDescontoCorrenteJpaRepository;
    }

    @Override
    public String recuperaCodigoCorrente() {
        return politicaDescontoCorrenteJpaRepository.findById(PoliticaDescontoCorrenteJpa.ID_UNICO)
            .map(PoliticaDescontoCorrenteJpa::getCodigo)
            .orElseThrow(() -> new IllegalStateException("Politica de desconto corrente nao definida"));
    }

    @Override
    @Transactional
    public void definirCodigoCorrente(String codigo) {
        PoliticaDescontoCorrenteJpa corrente = politicaDescontoCorrenteJpaRepository
            .findById(PoliticaDescontoCorrenteJpa.ID_UNICO).orElse(null);
        if (corrente == null) {
            politicaDescontoCorrenteJpaRepository.save(new PoliticaDescontoCorrenteJpa(codigo));
        } else {
            corrente.setCodigo(codigo);
        }
    }
}
