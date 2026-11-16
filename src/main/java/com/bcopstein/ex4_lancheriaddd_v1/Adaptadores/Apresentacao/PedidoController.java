package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters.PagamentoPedidoPresenter;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters.PedidoCanceladoPresenter;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters.StatusPedidoPresenter;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.CancelarPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.ConsultarStatusPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.PagarPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.CancelarPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.PagarPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.StatusPedidoResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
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
    private ConsultarStatusPedidoUC consultarStatusPedidoUC;
    private CancelarPedidoUC cancelarPedidoUC;
    private PagarPedidoUC pagarPedidoUC;

    public PedidoController(SubmeterPedidoUC submeterPedidoUC, ConsultarStatusPedidoUC consultarStatusPedidoUC,
                            CancelarPedidoUC cancelarPedidoUC, PagarPedidoUC pagarPedidoUC) {
        this.submeterPedidoUC = submeterPedidoUC;
        this.consultarStatusPedidoUC = consultarStatusPedidoUC;
        this.cancelarPedidoUC = cancelarPedidoUC;
        this.pagarPedidoUC = pagarPedidoUC;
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

    //UC7 - Consultar status do pedido
    @GetMapping("/{id}/status")
    @CrossOrigin("*")
    public StatusPedidoPresenter consultarStatus(@PathVariable(value = "id") long id) {
        StatusPedidoResponse response = consultarStatusPedidoUC.run(id);
        if (response == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido inexistente: " + id);
        }
        return new StatusPedidoPresenter(response.id(), response.status().name(),
            response.historico().stream()
                .map(r -> new StatusPedidoPresenter.Registro(r.status().name(), r.dataHora()))
                .toList());
    }

    //UC8 - Cancelar pedido
    @PostMapping("/{id}/cancelar")
    @CrossOrigin("*")
    public PedidoCanceladoPresenter cancelarPedido(@PathVariable(value = "id") long id) {
        CancelarPedidoResponse response;
        try {
            response = cancelarPedidoUC.run(id);
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
        if (response == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido inexistente: " + id);
        }
        return new PedidoCanceladoPresenter(response.id(), response.status().name());
    }

    //UC9 - Pagar pedido
    @PostMapping("/{id}/pagar")
    @CrossOrigin("*")
    public PagamentoPedidoPresenter pagarPedido(@PathVariable(value = "id") long id) {
        PagarPedidoResponse response;
        try {
            response = pagarPedidoUC.run(id);
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
        if (response == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido inexistente: " + id);
        }
        return new PagamentoPedidoPresenter(response.id(), response.status().name(), response.dataHoraPagamento(),
            "Pagamento confirmado! O numero do seu pedido e " + response.id()
                + ". Acompanhe o status pelo aplicativo.");
    }

}
