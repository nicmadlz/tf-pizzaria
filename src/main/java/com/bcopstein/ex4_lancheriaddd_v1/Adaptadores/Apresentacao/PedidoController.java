package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters.PagamentoPedidoPresenter;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters.PedidoCanceladoPresenter;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters.StatusPedidoPresenter;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.CancelarPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.ConsultarStatusPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.PagarPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.CancelarPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.PagarPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.StatusPedidoResponse;
import org.springframework.web.server.ResponseStatusException;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters.PedidoPresenter;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Seguranca.UsuarioLogado;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.ListarPedidosEntreguesUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.SubmeterPedidoRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.SubmeterPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.SubmeterPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;

@RestController
@RequestMapping("/pedido")
public class PedidoController {
    private SubmeterPedidoUC submeterPedidoUC;
    private ListarPedidosEntreguesUC listarPedidosEntreguesUC;
    private ConsultarStatusPedidoUC consultarStatusPedidoUC;
    private CancelarPedidoUC cancelarPedidoUC;
    private PagarPedidoUC pagarPedidoUC;

    public PedidoController(SubmeterPedidoUC submeterPedidoUC, ListarPedidosEntreguesUC listarPedidosEntreguesUC,
                            ConsultarStatusPedidoUC consultarStatusPedidoUC, CancelarPedidoUC cancelarPedidoUC,
                            PagarPedidoUC pagarPedidoUC) {
        this.submeterPedidoUC = submeterPedidoUC;
        this.listarPedidosEntreguesUC = listarPedidosEntreguesUC;
        this.consultarStatusPedidoUC = consultarStatusPedidoUC;
        this.cancelarPedidoUC = cancelarPedidoUC;
        this.pagarPedidoUC = pagarPedidoUC;
    }

    //UC6 - Submeter pedido
    // O cpf vem do token de quem esta logado, e nao do corpo da requisicao:
    // assim um cliente nao consegue fazer pedido em nome de outro.
    @PostMapping
    @CrossOrigin("*")
    public PedidoPresenter submeterPedido(@AuthenticationPrincipal UsuarioLogado usuario,
                                          @RequestBody SubmeterPedidoRequest request) {
        if (usuario.cpf() == null) {
            // O administrador nao e cliente, entao nao pode fazer pedidos
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Somente clientes podem fazer pedidos");
        }
        try {
            SubmeterPedidoRequest pedidoDoUsuario =
                new SubmeterPedidoRequest(usuario.cpf(), request.enderecoEntrega(), request.itens());
            SubmeterPedidoResponse response = submeterPedidoUC.run(pedidoDoUsuario);
            return montaPresenter(response.pedido(), response.aprovado(), response.itensIndisponiveis());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    //UC10 - Listar os pedidos entregues do cliente logado entre duas datas
    // Exemplo: GET /pedido/entregues?de=2026-11-01&ate=2026-11-30
    @GetMapping("/entregues")
    @CrossOrigin("*")
    public List<PedidoPresenter> listarEntregues(@AuthenticationPrincipal UsuarioLogado usuario,
            @RequestParam("de") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
            @RequestParam("ate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate) {
        try {
            return listarPedidosEntreguesUC.run(usuario.cpf(), de, ate).stream()
                .map(p -> montaPresenter(p, true, List.of()))
                .toList();
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    private PedidoPresenter montaPresenter(Pedido pedido, boolean aprovado, List<Produto> indisponiveis) {
        return new PedidoPresenter(
            aprovado ? pedido.getId() : null,
            aprovado ? pedido.getStatus().name() : "NEGADO",
            pedido.getCliente().getCpf(),
            pedido.getEnderecoEntrega(),
            pedido.getItens().stream()
                .map(i -> new PedidoPresenter.Item(i.getItem().getId(), i.getItem().getDescricao(),
                    i.getQuantidade(), i.getItem().getPreco()))
                .toList(),
            pedido.getValor(), pedido.getImpostos(), pedido.getDesconto(), pedido.getValorCobrado(),
            indisponiveis.stream()
                .map(p -> new PedidoPresenter.ItemIndisponivel(p.getId(), p.getDescricao()))
                .toList());
    }

    //UC7 - Consultar status do pedido
    @GetMapping("/{id}/status")
    @CrossOrigin("*")
    public StatusPedidoPresenter consultarStatus(@AuthenticationPrincipal UsuarioLogado usuario,
            @PathVariable(value = "id") long id) {
        StatusPedidoResponse response = consultarStatusPedidoUC.run(id, usuario.cpf());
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
    public PedidoCanceladoPresenter cancelarPedido(@AuthenticationPrincipal UsuarioLogado usuario,
            @PathVariable(value = "id") long id) {
        CancelarPedidoResponse response;
        try {
            response = cancelarPedidoUC.run(id, usuario.cpf());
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
    public PagamentoPedidoPresenter pagarPedido(@AuthenticationPrincipal UsuarioLogado usuario,
            @PathVariable(value = "id") long id) {
        PagarPedidoResponse response;
        try {
            response = pagarPedidoUC.run(id, usuario.cpf());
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
