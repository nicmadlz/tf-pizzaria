package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

public interface IPagamentoService {
    // Cobra o valor do pedido; devolve true se o pagamento foi aprovado
    boolean efetuaPagamento(Pedido pedido);
}
