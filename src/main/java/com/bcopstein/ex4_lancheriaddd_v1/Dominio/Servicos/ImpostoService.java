package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos.ImpostoStrategy;

@Service
public class ImpostoService implements IImpostoService {
    private final ImpostoStrategy estrategia;

    @Autowired
    public ImpostoService(List<ImpostoStrategy> estrategias, @Value("${imposto.lei}") String lei) {
        this.estrategia = estrategias.stream()
            .filter(e -> e.getLei().equals(lei))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("Lei de imposto nao suportada: " + lei));
    }

    @Override
    public String leiAplicada() {
        return estrategia.getLei();
    }

    @Override
    public double calcularImposto(double valorItens) {
        return estrategia.calcular(valorItens);
    }
}
