package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades;

import java.time.LocalDateTime;
import java.util.List;

public class Pedido {
    public enum Status {
        NOVO,
        APROVADO,
        PAGO,
        AGUARDANDO,
        PREPARACAO,
        PRONTO,
        TRANSPORTE,
        ENTREGUE,
        CANCELADO
    }
    private long id;
    private Cliente cliente;
    private String enderecoEntrega;
    private LocalDateTime dataHoraSubmissao;
    private LocalDateTime dataHoraPagamento;
    private List<ItemPedido> itens;
    private Status status;
    private double valor;
    private double impostos;
    private double desconto;
    private double valorCobrado;
    private List<RegistroStatus> historico;

    public Pedido(long id, Cliente cliente, String enderecoEntrega, LocalDateTime dataHoraSubmissao,
            LocalDateTime dataHoraPagamento, List<ItemPedido> itens, Pedido.Status status, double valor,
            double impostos, double desconto, double valorCobrado) {
        this(id, cliente, enderecoEntrega, dataHoraSubmissao, dataHoraPagamento, itens, status, valor,
            impostos, desconto, valorCobrado, List.of());
    }

    // Construtor com o historico de mudancas de status (estado + data/hora)
    public Pedido(long id, Cliente cliente, String enderecoEntrega, LocalDateTime dataHoraSubmissao,
            LocalDateTime dataHoraPagamento, List<ItemPedido> itens, Pedido.Status status, double valor,
            double impostos, double desconto, double valorCobrado, List<RegistroStatus> historico) {
        this.id = id;
        this.cliente = cliente;
        this.enderecoEntrega = enderecoEntrega;
        this.dataHoraSubmissao = dataHoraSubmissao;
        this.dataHoraPagamento = dataHoraPagamento;
        this.itens = itens;
        this.status = status;
        this.valor = valor;
        this.impostos = impostos;
        this.desconto = desconto;
        this.valorCobrado = valorCobrado;
        this.historico = historico;
    }

    public long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public String getEnderecoEntrega() {
        return enderecoEntrega;
    }

    public LocalDateTime getDataHoraSubmissao() {
        return dataHoraSubmissao;
    }

    public LocalDateTime getDataHoraPagamento() {
        return dataHoraPagamento;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status){
        this.status = status;
    }

    public double getValor() {
        return valor;
    }

    public double getImpostos() {
        return impostos;
    }

    public double getDesconto() {
        return desconto;
    }

    public double getValorCobrado() {
        return valorCobrado;
    }

    public List<RegistroStatus> getHistorico() {
        return historico;
    }
}
