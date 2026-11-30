package entity;

import enums.StatusLocacao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;
import java.util.UUID;

public class Locacao {
    private String id;
    private LocalDate data_envio;
    private LocalDate data_devolucao;
    private double preco;
    private String id_produto;
    private String id_vendedor;
    private String id_cliente;
    private StatusLocacao status;
    private LocalDateTime data_criacao;

    public Locacao(String id, String idProduto, String idCliente, String idVendedor, double preco,
                   LocalDate dataEnvio, LocalDate dataDevolucao,
                   StatusLocacao status, LocalDateTime dataCriacao) {
        this.id = id;
        this.id_produto = idProduto;
        this.id_cliente = idCliente;
        this.id_vendedor = idVendedor;
        this.preco = preco;
        this.data_envio = dataEnvio;
        this.data_devolucao = dataDevolucao;
        this.status = status;
        this.data_criacao = dataCriacao;
    }
    public LocalDate getData_envio() {

        return data_envio;
    }
    public void setData_envio(LocalDate data_envio) {

        this.data_envio = data_envio;
    }
    public LocalDate getData_devolucao() {

        return data_devolucao;
    }
    public void setData_devolucao(LocalDate data_devolucao) {

        this.data_devolucao = data_devolucao;
    }
    public double getPreco() {

        return preco;
    }
    public void setPreco(int preco) {

        this.preco = preco;
    }
    public String getId_vendedor() {

        return id_vendedor;
    }
    public void setId_vendedor(String id_vendedor) {

        this.id_vendedor = id_vendedor;
    }
    public String getId_cliente() {

        return id_cliente;
    }
    public void setId_cliente(String id_cliente) {

        this.id_cliente = id_cliente;
    }
    public StatusLocacao getStatus() {

        return status;
    }
    public void setStatus(StatusLocacao status) {

        this.status = status;
    }
    public LocalDateTime getData_criacao() {

        return data_criacao;
    }
    public void setData_criacao(LocalDateTime data_criacao) {

        this.data_criacao = data_criacao;
    }
    public String getIdProduto() {

        return id_produto;
    }
    public void setIdVendedor(String idFuncionario) {

        this.id_vendedor = idFuncionario;
    }
    public String getId() {

        return id;
    }
    public String getIdCliente() {
    return id_cliente;
    }
    public String getIdVendedor() {

        return id_vendedor;
    }
}
