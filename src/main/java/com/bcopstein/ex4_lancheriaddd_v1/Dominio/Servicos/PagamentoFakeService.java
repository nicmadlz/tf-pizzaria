package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import org.springframework.stereotype.Service;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

// Implementacao "fake": sempre aprova. Sera trocada por um meio de pagamento real implementando IPagamentoService.
@Service
public class PagamentoFakeService implements IPagamentoService {
    @Override
    public boolean efetuaPagamento(Pedido pedido) {
        System.out.println("Pagamento aprovado (fake) do pedido " + pedido.getId() + ": " + pedido.getValorCobrado());
        return true;
    }
}
