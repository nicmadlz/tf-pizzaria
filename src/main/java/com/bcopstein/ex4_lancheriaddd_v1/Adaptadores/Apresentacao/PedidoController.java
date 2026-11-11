package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters.PedidoPresenter;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.SubmeterPedidoRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.SubmeterPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.SubmeterPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

@RestController
@RequestMapping("/pedido")
public class PedidoController {
    private SubmeterPedidoUC submeterPedidoUC;

    public PedidoController(SubmeterPedidoUC submeterPedidoUC) {
        this.submeterPedidoUC = submeterPedidoUC;
    }

    //UC6 - Submeter pedido 
    @PostMapping
    @CrossOrigin("*")
    public PedidoPresenter submeterPedido(@RequestBody SubmeterPedidoRequest request) {
        try {
            SubmeterPedidoResponse response = submeterPedidoUC.run(request);
            Pedido pedido = response.pedido();
            return new PedidoPresenter(
                response.aprovado() ? pedido.getId() : null,
                response.aprovado() ? pedido.getStatus().name() : "NEGADO",
                pedido.getCliente().getCpf(),
                pedido.getEnderecoEntrega(),
                pedido.getItens().stream()
                    .map(i -> new PedidoPresenter.Item(i.getItem().getId(), i.getItem().getDescricao(),
                        i.getQuantidade(), i.getItem().getPreco()))
                    .toList(),
                pedido.getValor(), pedido.getImpostos(), pedido.getDesconto(), pedido.getValorCobrado(),
                response.itensIndisponiveis().stream()
                    .map(p -> new PedidoPresenter.ItemIndisponivel(p.getId(), p.getDescricao()))
                    .toList());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
