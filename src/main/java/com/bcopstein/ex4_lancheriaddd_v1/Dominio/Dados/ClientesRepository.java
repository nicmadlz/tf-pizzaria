package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados;

import java.util.List;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;

public interface ClientesRepository {
    Cliente recuperaPorCpf(String cpf);
    void salva(Cliente cliente);
    List<Cliente> todos();
}
