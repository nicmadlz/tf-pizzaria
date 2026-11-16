package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.CadastrarClienteRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ClientesRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.UsuariosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;

// UC11 - Cadastrar um usuario (cliente). O email e o usuario de login.
@Component
public class CadastrarClienteUC {
    private ClientesRepository clientesRepository;
    private UsuariosRepository usuariosRepository;
    private PasswordEncoder passwordEncoder;

    @Autowired
    public CadastrarClienteUC(ClientesRepository clientesRepository, UsuariosRepository usuariosRepository,
                              PasswordEncoder passwordEncoder) {
        this.clientesRepository = clientesRepository;
        this.usuariosRepository = usuariosRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Lanca IllegalArgumentException se algum dado for invalido
    // e IllegalStateException se o cpf ou o email ja estiverem cadastrados.
    @Transactional
    public Cliente run(CadastrarClienteRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Dados do cadastro nao informados");
        }
        obrigatorio(request.nome(), "nome");
        obrigatorio(request.celular(), "celular");
        obrigatorio(request.endereco(), "endereco");
        obrigatorio(request.cpf(), "cpf");
        obrigatorio(request.email(), "email");
        obrigatorio(request.senha(), "senha");

        String cpf = request.cpf().trim();
        if (!cpf.matches("\\d{11}")) {
            throw new IllegalArgumentException("CPF deve ter 11 digitos (somente numeros)");
        }
        String email = request.email().trim().toLowerCase();
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Email invalido");
        }
        // BCrypt so usa os primeiros 72 bytes da senha, por isso o limite maximo
        if (request.senha().length() < 8 || request.senha().length() > 72) {
            throw new IllegalArgumentException("A senha deve ter entre 8 e 72 caracteres");
        }

        if (clientesRepository.recuperaPorCpf(cpf) != null) {
            throw new IllegalStateException("CPF ja cadastrado");
        }
        if (usuariosRepository.recuperaPorEmail(email) != null) {
            throw new IllegalStateException("Email ja cadastrado");
        }

        Cliente cliente = new Cliente(cpf, request.nome().trim(), request.celular().trim(),
                                      request.endereco().trim(), email);
        clientesRepository.salva(cliente);
        // Nunca guardamos a senha "pura": so o hash gerado pelo BCrypt
        usuariosRepository.salva(new Usuario(email, passwordEncoder.encode(request.senha()),
                                             Usuario.Papel.CLIENTE, cpf));
        return cliente;
    }

    private void obrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Campo obrigatorio: " + campo);
        }
    }
}
