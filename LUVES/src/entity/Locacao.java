package entity;

import enums.StatusLocacao;
import exception.RegraDeNegocioException;
import utils.GeradorID;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Locacao {
    private String id;
    private LocalDate dataEnvio;
    private LocalDate dataDevolucao;
    private double preco;
    private String idProduto;
    private String idVendedor;
    private String idCliente;
    private StatusLocacao status;
    private LocalDateTime dataCriacao;

    public Locacao(String idProduto, String idCliente, double preco,
                   LocalDate dataEnvio, LocalDate dataDevolucao) {
        if (idProduto == null || idProduto.isBlank()) {
            throw new RegraDeNegocioException("Peça é obrigatória para a locação.");
        }
        if (idCliente == null || idCliente.isBlank()) {
            throw new RegraDeNegocioException("Cliente é obrigatório para a locação.");
        }
        setPreco(preco);
        definirPeriodo(dataEnvio, dataDevolucao);

        this.id = GeradorID.gerarID();
        this.idProduto = idProduto;
        this.idCliente = idCliente;
        this.idVendedor = null;
        this.status = StatusLocacao.PENDENTE;
        this.dataCriacao = LocalDateTime.now();
    }
    public Locacao(String id, String idProduto, String idCliente, String idVendedor, double preco,
                   LocalDate dataEnvio, LocalDate dataDevolucao,
                   StatusLocacao status, LocalDateTime dataCriacao) {
        this.id = id;
        this.idProduto = idProduto;
        this.idCliente = idCliente;
        this.idVendedor = idVendedor;
        this.preco = preco;
        this.dataEnvio = dataEnvio;
        this.dataDevolucao = dataDevolucao;
        this.status = status;
        this.dataCriacao = dataCriacao;
    }

    public void confirmar(String idVendedor) {
        if (idVendedor == null || idVendedor.isBlank()) {
            throw new RegraDeNegocioException("Vendedor é obrigatório para confirmar a locação.");
        }
        if (this.status != StatusLocacao.PENDENTE) {
            throw new RegraDeNegocioException("Apenas locações pendentes podem ser confirmadas.");
        }
        this.status = StatusLocacao.CONFIRMADA;
        this.idVendedor = idVendedor;
    }
    public boolean cancelar(String idVendedor) {
        if (idVendedor == null || idVendedor.isBlank()) {
            throw new RegraDeNegocioException("Vendedor é obrigatório para cancelar a locação.");
        }
        if (this.status != StatusLocacao.PENDENTE && this.status != StatusLocacao.CONFIRMADA) {
            throw new RegraDeNegocioException("Esta locação não pode mais ser cancelada.");
        }
        boolean estavaConfirmada = (this.status == StatusLocacao.CONFIRMADA);
        this.status = StatusLocacao.CANCELADA;
        this.idVendedor = idVendedor;
        return estavaConfirmada;
    }
    public void enviarParaFinanceiro() {
        if (this.status != StatusLocacao.CONFIRMADA) {
            throw new RegraDeNegocioException("Só é possível enviar contrato de locação confirmada.");
        }
        this.status = StatusLocacao.ENVIADA_FINANCEIRO;
    }
    private void definirPeriodo(LocalDate dataEnvio, LocalDate dataDevolucao) {
        if (dataEnvio == null || dataDevolucao == null) {
            throw new RegraDeNegocioException("Datas de envio e devolução são obrigatórias.");
        }
        if (dataEnvio.isBefore(LocalDate.now())) {
            throw new RegraDeNegocioException("A data de envio não pode estar no passado.");
        }
        if (dataDevolucao.isBefore(dataEnvio)) {
            throw new RegraDeNegocioException("A data de devolução não pode ser anterior à data de envio.");
        }
        this.dataEnvio = dataEnvio;
        this.dataDevolucao = dataDevolucao;
    }
    public void setPreco(double preco) {
        if (preco <= 0) {
            throw new RegraDeNegocioException("O valor da locação deve ser maior que zero.");
        }
        this.preco = preco;
    }
    public String getId() { return id; }
    public String getIdProduto() { return idProduto; }
    public String getIdCliente() { return idCliente; }
    public String getIdVendedor() { return idVendedor; }
    public double getPreco() { return preco; }
    public LocalDate getDataEnvio() { return dataEnvio; }
    public LocalDate getDataDevolucao() { return dataDevolucao; }
    public StatusLocacao getStatus() { return status; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
}