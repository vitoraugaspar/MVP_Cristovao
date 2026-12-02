package dto;

import java.time.LocalDate;

public class LocacaoRequest {
    private String idCliente;
    private String idProduto;
    private LocalDate dataEnvio;
    private LocalDate dataDevolucao;

    public LocacaoRequest(String idCliente, String idProduto, LocalDate dataEnvio, LocalDate dataDevolucao) {
        this.idCliente = idCliente;
        this.idProduto = idProduto;
        this.dataEnvio = dataEnvio;
        this.dataDevolucao = dataDevolucao;
    }

    public String getIdCliente() { return idCliente; }
    public void setIdCliente(String idCliente) { this.idCliente = idCliente; }
    public String getIdProduto() { return idProduto; }
    public void setIdProduto(String idProduto) { this.idProduto = idProduto; }
    public LocalDate getDataEnvio() { return dataEnvio; }
    public void setDataEnvio(LocalDate dataEnvio) { this.dataEnvio = dataEnvio; }
    public LocalDate getDataDevolucao() { return dataDevolucao; }
    public void setDataDevolucao(LocalDate dataDevolucao) { this.dataDevolucao = dataDevolucao; }
}