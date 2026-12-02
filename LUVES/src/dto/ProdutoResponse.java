package dto;

import entity.Produto;
import enums.Disponibilidade;

public class ProdutoResponse {
    private final String id;
    private final String nome;
    private final double preco;
    private final String cor;
    private final int tamanho;
    private final String tipo;
    private final Disponibilidade disponibilidade;

    public ProdutoResponse(Produto produto) {
        this.id = produto.getId();
        this.nome = produto.getNome();
        this.preco = produto.getPreco();
        this.cor = produto.getCor();
        this.tamanho = produto.getTamanho();
        this.tipo = produto.getTipo();
        this.disponibilidade = produto.getDisponibilidade();
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public double getPreco() { return preco; }
    public String getCor() { return cor; }
    public int getTamanho() { return tamanho; }
    public String getTipo() { return tipo; }
    public Disponibilidade getDisponibilidade() { return disponibilidade; }
}