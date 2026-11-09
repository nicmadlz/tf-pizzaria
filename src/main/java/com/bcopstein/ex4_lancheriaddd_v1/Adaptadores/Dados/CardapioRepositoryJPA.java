package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.CardapioCorrenteJpa;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.CardapioCorrenteJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.CardapioJpa;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.CardapioJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.CardapioRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ProdutosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.CabecalhoCardapio;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cardapio;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;

@Repository
@Transactional(readOnly = true)
public class CardapioRepositoryJPA implements CardapioRepository {
    private CardapioJpaRepository cardapioJpaRepository;
    private CardapioCorrenteJpaRepository cardapioCorrenteJpaRepository;
    private ProdutosRepository produtosRepository;

    public CardapioRepositoryJPA(CardapioJpaRepository cardapioJpaRepository,
                                 CardapioCorrenteJpaRepository cardapioCorrenteJpaRepository,
                                 ProdutosRepository produtosRepository) {
        this.cardapioJpaRepository = cardapioJpaRepository;
        this.cardapioCorrenteJpaRepository = cardapioCorrenteJpaRepository;
        this.produtosRepository = produtosRepository;
    }

    @Override
    public Cardapio recuperaPorId(long id) {
        return cardapioJpaRepository.findById(id).map(CardapioJpa::paraDominio).orElse(null);
    }

    @Override
    public Cardapio recuperaCardapioCorrente() {
        return cardapioCorrenteJpaRepository.findById(CardapioCorrenteJpa.ID_UNICO)
            .map(corrente -> corrente.getCardapio().paraDominio())
            .orElse(null);
    }

    @Override
    public List<Produto> indicacoesDoChef() {
        return List.of(produtosRepository.recuperaProdutoPorid(2L));
    }

    @Override
    public List<CabecalhoCardapio> cardapiosDisponiveis() {
        return cardapioJpaRepository.findAll().stream().map(CardapioJpa::cabecalhoParaDominio).toList();
    }

    @Override
    @Transactional
    public void definirCardapioCorrente(long id) {
        CardapioJpa cardapio = cardapioJpaRepository.getReferenceById(id);
        CardapioCorrenteJpa corrente = cardapioCorrenteJpaRepository.findById(CardapioCorrenteJpa.ID_UNICO).orElse(null);
        if (corrente == null) {
            cardapioCorrenteJpaRepository.save(new CardapioCorrenteJpa(cardapio));
        } else {
            corrente.setCardapio(cardapio);
        }
    }
}
