package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PoliticaDescontoRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.PoliticaDesconto;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos.DescontoStrategy;

@Service
public class DescontoService implements IDescontoService {
    private final Map<String, DescontoStrategy> estrategias;
    private final PoliticaDescontoRepository politicaDescontoRepository;

    @Autowired
    public DescontoService(List<DescontoStrategy> estrategias, PoliticaDescontoRepository politicaDescontoRepository) {
        this.estrategias = estrategias.stream()
            .collect(Collectors.toMap(DescontoStrategy::getCodigo, Function.identity()));
        this.politicaDescontoRepository = politicaDescontoRepository;
    }

    @Override
    public List<PoliticaDesconto> listarPoliticas() {
        return estrategias.values().stream()
            .map(this::paraPolitica)
            .sorted(Comparator.comparing(PoliticaDesconto::codigo))
            .toList();
    }

    @Override
    public PoliticaDesconto recuperaPoliticaCorrente() {
        return paraPolitica(estrategiaCorrente());
    }

    @Override
    public PoliticaDesconto definirPoliticaCorrente(String codigo) {
        DescontoStrategy estrategia = estrategias.get(codigo);
        if (estrategia == null) {
            throw new IllegalArgumentException("Politica de desconto inexistente: " + codigo);
        }
        politicaDescontoRepository.definirCodigoCorrente(codigo);
        return paraPolitica(estrategia);
    }

    @Override
    public double calcularDesconto(double valorItens, int pedidosRecentes) {
        return estrategiaCorrente().calcular(valorItens, pedidosRecentes);
    }

    private DescontoStrategy estrategiaCorrente() {
        String codigo = politicaDescontoRepository.recuperaCodigoCorrente();
        DescontoStrategy estrategia = estrategias.get(codigo);
        if (estrategia == null) {
            throw new IllegalStateException("Politica de desconto corrente invalida: " + codigo);
        }
        return estrategia;
    }

    private PoliticaDesconto paraPolitica(DescontoStrategy estrategia) {
        return new PoliticaDesconto(estrategia.getCodigo(), estrategia.getDescricao());
    }
}
