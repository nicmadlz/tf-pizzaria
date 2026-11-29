package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters.ClientePresenter;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters.LoginPresenter;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Seguranca.JwtService;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.CadastrarClienteUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.EntrarSistemaUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.CadastrarClienteRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.LoginRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;

@RestController
@RequestMapping("/usuario")
public class UsuarioController {
    private CadastrarClienteUC cadastrarClienteUC;
    private EntrarSistemaUC entrarSistemaUC;
    private JwtService jwtService;

    public UsuarioController(CadastrarClienteUC cadastrarClienteUC, EntrarSistemaUC entrarSistemaUC,
                          JwtService jwtService) {
        this.cadastrarClienteUC = cadastrarClienteUC;
        this.entrarSistemaUC = entrarSistemaUC;
        this.jwtService = jwtService;
    }

    //UC11 - Cadastrar usuario (cliente)
    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    @CrossOrigin("*")
    public ClientePresenter cadastrar(@RequestBody CadastrarClienteRequest request) {
        try {
            Cliente c = cadastrarClienteUC.run(request);
            return new ClientePresenter(c.getCpf(), c.getNome(), c.getCelular(), c.getEndereco(), c.getEmail());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    //UC12 - Entrar no sistema: devolve o token JWT que vai no cabecalho "Authorization: Bearer <token>"
    @PostMapping("/login")
    @CrossOrigin("*")
    public LoginPresenter login(@RequestBody LoginRequest request) {
        Usuario usuario = entrarSistemaUC.run(request);
        if (usuario == null) {
            // Mesma mensagem para email ou senha errados, para nao revelar qual dos dois falhou
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email ou senha invalidos");
        }
        return new LoginPresenter(jwtService.geraToken(usuario), usuario.getPapel().name());
    }
}
