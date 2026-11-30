package dto;

import enums.Disponibilidade;
import java.util.UUID;

public class ProdutoRequest {
    private UUID id;
    private String nome;
    private double preco;
    private String cor;
    private int tamanho;
    private String tipo;
    private Disponibilidade disponibilidade;

    public ProdutoRequest(String nome, double preco, String cor, int tamanho, String tipo, Disponibilidade disponibilidade) {
        this.id = UUID.randomUUID();
        this.nome = nome;
        this.preco = preco;
        this.cor = cor;
        this.tamanho = tamanho;
        this.tipo = tipo;
        this.disponibilidade =disponibilidade;
    }

    public String getNome() {
        return nome;
    }
    public void setNome(String nome) {
        this.nome = nome;
    }
    public double getPreco() {
        return preco;
    }
    public void setPreco(double preco) {
        this.preco = preco;
    }
    public String getCor() {
        return cor;
    }
    public void setCor(String cor) {
        this.cor = cor;
    }
    public int getTamanho() {
        return tamanho;
    }
    public void setTamanho(int tamanho) {
        this.tamanho = tamanho;
    }
    public String getTipo() {
        return tipo;
    }
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
    public Disponibilidade getDisponibilidade() {
        return disponibilidade;
    }
    public void setDisponibilidade(Disponibilidade disponibilidade) {
        this.disponibilidade = disponibilidade;
    }
}
