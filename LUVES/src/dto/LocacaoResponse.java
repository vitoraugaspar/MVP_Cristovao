package dto;

import entity.Locacao;
import enums.StatusLocacao;
import java.time.LocalDate;

public class LocacaoResponse {
    private final String id;
    private final String nomePeca;
    private final String nomeCliente;
    private final String nomeVendedor;
    private final double preco;
    private final LocalDate dataEnvio;
    private final LocalDate dataDevolucao;
    private final StatusLocacao status;

    public LocacaoResponse(Locacao locacao, String nomePeca, String nomeCliente, String nomeVendedor) {
        this.id = locacao.getId();
        this.nomePeca = nomePeca;
        this.nomeCliente = nomeCliente;
        this.nomeVendedor = nomeVendedor;
        this.preco = locacao.getPreco();
        this.dataEnvio = locacao.getDataEnvio();
        this.dataDevolucao = locacao.getDataDevolucao();
        this.status = locacao.getStatus();
    }
    public String getId() { return id; }
    public String getNomePeca() { return nomePeca; }
    public String getNomeCliente() { return nomeCliente; }
    public String getNomeVendedor() { return nomeVendedor; }
    public double getPreco() { return preco; }
    public LocalDate getDataEnvio() { return dataEnvio; }
    public LocalDate getDataDevolucao() { return dataDevolucao; }
    public StatusLocacao getStatus() { return status; }
}