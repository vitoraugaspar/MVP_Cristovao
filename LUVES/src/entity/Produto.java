package entity;

import dto.ProdutoRequest;
import enums.Disponibilidade;
import utils.GeradorID;

import java.util.UUID;

public class Produto {
    private String id;
    private String nome;
    private double preco;
    private String cor;
    private int tamanho;
    private String tipo;
    private Disponibilidade disponibilidade;

    public Produto(ProdutoRequest request) {
        this.id = new GeradorID().gerarID();
        this.nome = request.getNome();
        this.preco = request.getPreco();
        this.cor = request.getCor();
        this.tamanho = request.getTamanho();
        this.tipo = request.getTipo();
        this.disponibilidade = Disponibilidade.DISPONIVEL;
    }
    public Produto(String nome, double preco, String cor, int tamanho, String tipo, Disponibilidade disponibilidade) {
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
    public String getId() {

        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public boolean isDisponivel() {
        if (getDisponibilidade() != Disponibilidade.DISPONIVEL){
        return false;
        }
        return true;
    }
}
