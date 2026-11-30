package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Seguranca.JwtService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ClientesRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ProdutosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.RegistroStatus;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;

/*
 * Casos de teste de integracao do caso de uso UC6 (Spring + JPA + H2, lei de imposto LEI-10000,
 * politica de desconto inicial FidelidadePadrao). Cada teste e desfeito ao final (rollback).
 * Cliente 9001; produto 1 custa 5500 e produto 3 custa 4000; estoque inicial de 30 porcoes por ingrediente.
 *
 *   CT1: POST /pedido com produto 1 x2 retorna APROVADO com id, valor 11000, imposto 1100,
 *        desconto 0 e valor cobrado 12100
 *   CT2: POST /pedido com produto 3 x31 (mais que o estoque) retorna NEGADO, sem id,
 *        listando o produto 3 como indisponivel
 *   CT3: apos 4 pedidos aprovados, o 5o recebe desconto de 7% (produto 1 x1: desconto 385)
 *   CT4: cliente inexistente retorna 400
 *   CT5: produto inexistente retorna 400
 *   CT6: pedido sem itens retorna 400
 *   CT7: UC10 lista so os pedidos ENTREGUES do cliente logado no periodo
 *   CT8: UC10 nao mostra pedidos de outro cliente
 *   CT9: UC10 com data inicial depois da final retorna 400
 *   CT10: administrador (sem cpf) tentando fazer pedido retorna 403
 *   CT11: UC10 usa a data de entrega: pedido enviado ha 10 dias e entregue hoje aparece no periodo de hoje
 */
@SpringBootTest(properties = "imposto.lei=LEI-10000")
@AutoConfigureMockMvc
@Transactional
class PedidoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PedidosRepository pedidosRepository;

    @Autowired
    private ClientesRepository clientesRepository;

    @Autowired
    private ProdutosRepository produtosRepository;

    private String tokenDoCliente(String cpf) {
        return jwtService.geraToken(new Usuario("teste@email.com", "x", Usuario.Papel.CLIENTE, cpf));
    }

    // Grava direto no banco um pedido do cliente com o status desejado
    // Grava direto no banco um pedido do cliente que chegou ao status desejado agora,
    // com o registro correspondente no historico (como fazem a cozinha e a entrega do UC9)
    private void gravaPedido(String cpf, Pedido.Status status) {
        gravaPedido(cpf, status, LocalDateTime.now());
    }

    private void gravaPedido(String cpf, Pedido.Status status, LocalDateTime submetidoEm) {
        List<ItemPedido> itens = List.of(new ItemPedido(produtosRepository.recuperaProdutoPorid(1), 1));
        pedidosRepository.salva(new Pedido(0, clientesRepository.recuperaPorCpf(cpf), "Rua das Flores, 100",
            submetidoEm, null, itens, status, 5500, 550, 0, 6050,
            List.of(new RegistroStatus(status, LocalDateTime.now()))));
    }

    private ResultActions listarEntregues(String cpf, LocalDate de, LocalDate ate) throws Exception {
        return mockMvc.perform(get("/pedido/entregues").param("de", de.toString()).param("ate", ate.toString())
            .header("Authorization", "Bearer " + tokenDoCliente(cpf)));
    }

    // O cpf do pedido vem do token do cliente logado
    private ResultActions submeter(String cpf, String itensJson) throws Exception {
        String token = tokenDoCliente(cpf);
        String corpo = "{\"enderecoEntrega\":\"Rua das Flores, 100\",\"itens\":" + itensJson + "}";
        return mockMvc.perform(post("/pedido").header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    @Test
    void ct1_aprovaPedidoEcalculaValores() throws Exception {
        submeter("9001", "[{\"produtoId\":1,\"quantidade\":2}]")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("APROVADO"))
            .andExpect(jsonPath("$.id", notNullValue()))
            .andExpect(jsonPath("$.valor").value(11000.0))
            .andExpect(jsonPath("$.impostos").value(1100.0))
            .andExpect(jsonPath("$.desconto").value(0.0))
            .andExpect(jsonPath("$.valorCobrado").value(12100.0))
            .andExpect(jsonPath("$.itensIndisponiveis", hasSize(0)));
    }

    @Test
    void ct2_negaPedidoPorFaltaDeIngredientes() throws Exception {
        submeter("9001", "[{\"produtoId\":3,\"quantidade\":31}]")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("NEGADO"))
            .andExpect(jsonPath("$.id").doesNotExist())
            .andExpect(jsonPath("$.itensIndisponiveis", hasSize(1)))
            .andExpect(jsonPath("$.itensIndisponiveis[0].produtoId").value(3));
    }

    @Test
    void ct3_quintoPedidoRecebeDescontoDeFidelidade() throws Exception {
        for (int i = 0; i < 4; i++) {
            submeter("9001", "[{\"produtoId\":1,\"quantidade\":1}]").andExpect(status().isOk());
        }
        submeter("9001", "[{\"produtoId\":1,\"quantidade\":1}]")
            .andExpect(jsonPath("$.desconto").value(385.0))
            .andExpect(jsonPath("$.valorCobrado").value(5500.0 - 385.0 + 550.0));
    }

    @Test
    void ct4_clienteInexistenteRetorna400() throws Exception {
        submeter("0000", "[{\"produtoId\":1,\"quantidade\":1}]").andExpect(status().isBadRequest());
    }

    @Test
    void ct5_produtoInexistenteRetorna400() throws Exception {
        submeter("9001", "[{\"produtoId\":99,\"quantidade\":1}]").andExpect(status().isBadRequest());
    }

    @Test
    void ct6_pedidoSemItensRetorna400() throws Exception {
        submeter("9001", "[]").andExpect(status().isBadRequest());
    }

    @Test
    void ct7_uc10ListaSomenteEntreguesNoPeriodo() throws Exception {
        gravaPedido("9001", Pedido.Status.ENTREGUE);
        gravaPedido("9001", Pedido.Status.APROVADO);
        LocalDate hoje = LocalDate.now();
        listarEntregues("9001", hoje.minusDays(1), hoje)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].status").value("ENTREGUE"))
            .andExpect(jsonPath("$[0].cpfCliente").value("9001"));
        listarEntregues("9001", hoje.minusDays(10), hoje.minusDays(5))
            .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void ct8_uc10NaoMostraPedidosDeOutroCliente() throws Exception {
        gravaPedido("9001", Pedido.Status.ENTREGUE);
        listarEntregues("9002", LocalDate.now(), LocalDate.now())
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void ct9_uc10PeriodoInvalidoRetorna400() throws Exception {
        listarEntregues("9001", LocalDate.now(), LocalDate.now().minusDays(1))
            .andExpect(status().isBadRequest());
    }

    @Test
    void ct10_administradorNaoFazPedido() throws Exception {
        String token = jwtService.geraToken(new Usuario("adm@teste.com", "x", Usuario.Papel.ADM, null));
        mockMvc.perform(post("/pedido").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"enderecoEntrega\":\"Rua X\",\"itens\":[{\"produtoId\":1,\"quantidade\":1}]}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void ct11_uc10UsaADataDeEntrega() throws Exception {
        gravaPedido("9001", Pedido.Status.ENTREGUE, LocalDateTime.now().minusDays(10));
        LocalDate hoje = LocalDate.now();
        listarEntregues("9001", hoje, hoje)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)));
    }
}
