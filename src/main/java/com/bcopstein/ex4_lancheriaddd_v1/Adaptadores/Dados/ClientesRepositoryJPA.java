package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.ClienteJpa;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.Jpa.ClienteJpaRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ClientesRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;

@Repository
@Transactional(readOnly = true)
public class ClientesRepositoryJPA implements ClientesRepository {
    private ClienteJpaRepository clienteJpaRepository;

    public ClientesRepositoryJPA(ClienteJpaRepository clienteJpaRepository) {
        this.clienteJpaRepository = clienteJpaRepository;
    }

    @Override
    public Cliente recuperaPorCpf(String cpf) {
        if (cpf == null) {
            return null;
        }
        return clienteJpaRepository.findById(cpf).map(ClienteJpa::paraDominio).orElse(null);
    }

    @Override
    @Transactional
    public void salva(Cliente cliente) {
        clienteJpaRepository.save(new ClienteJpa(cliente));
    }

    @Override
    public List<Cliente> todos() {
        return clienteJpaRepository.findAll().stream().map(ClienteJpa::paraDominio).toList();
    }
}
