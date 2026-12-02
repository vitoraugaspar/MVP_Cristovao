package entity;

import dto.ProdutoRequest;
import enums.Disponibilidade;
import exception.RegraDeNegocioException;
import utils.GeradorID;

public class Produto {
    private String id;
    private String nome;
    private double preco;
    private String cor;
    private int tamanho;
    private String tipo;
    private Disponibilidade disponibilidade;

    public Produto(ProdutoRequest request) {
        if (request == null) {
            throw new RegraDeNegocioException("Dados da peça são obrigatórios.");
        }
        this.id = GeradorID.gerarID();
        setNome(request.getNome());
        setPreco(request.getPreco());
        setCor(request.getCor());
        setTamanho(request.getTamanho());
        setTipo(request.getTipo());
        setDisponibilidade(request.getDisponibilidade() != null ? request.getDisponibilidade() : Disponibilidade.DISPONIVEL);
    }
    public Produto(String nome, double preco, String cor, int tamanho, String tipo, Disponibilidade disponibilidade) {
        this.id = GeradorID.gerarID();
        setNome(nome);
        setPreco(preco);
        setCor(cor);
        setTamanho(tamanho);
        setTipo(tipo);
        setDisponibilidade(disponibilidade != null ? disponibilidade : Disponibilidade.DISPONIVEL);
    }

    public void alterarDados(ProdutoRequest request) {
        if (request == null) {
            throw new RegraDeNegocioException("Dados da peça são obrigatórios.");
        }
        setNome(request.getNome());
        setPreco(request.getPreco());
        setCor(request.getCor());
        setTamanho(request.getTamanho());
        setTipo(request.getTipo());
        setDisponibilidade(request.getDisponibilidade());
    }
    public void reservarParaProva() {
        if (!isDisponivel()) {
            throw new RegraDeNegocioException("A peça '" + nome + "' não está disponível para agendamento.");
        }
        this.disponibilidade = Disponibilidade.INDISPONIVEL;
    }
    public void alugar() {
        if (!isDisponivel()) {
            throw new RegraDeNegocioException("A peça '" + nome + "' não está disponível para locação.");
        }
        this.disponibilidade = Disponibilidade.ALUGADO;
    }
    public void liberarSeReservada() {
        if (this.disponibilidade == Disponibilidade.INDISPONIVEL) {
            this.disponibilidade = Disponibilidade.DISPONIVEL;
        }
    }
    public void devolverSeAlugada() {
        if (this.disponibilidade == Disponibilidade.ALUGADO) {
            this.disponibilidade = Disponibilidade.DISPONIVEL;
        }
    }
    public boolean isDisponivel() {
        return this.disponibilidade == Disponibilidade.DISPONIVEL;
    }
    public String getId() { return id; }
    public void setId(String id) {
        if (id == null || id.isBlank()) {
            throw new RegraDeNegocioException("ID da peça é obrigatório.");
        }
        this.id = id;
    }
    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new RegraDeNegocioException("Nome da peça é obrigatório.");
        }
        this.nome = nome.trim();
    }
    public double getPreco() { return preco; }
    public void setPreco(double preco) {
        if (preco <= 0) {
            throw new RegraDeNegocioException("Preço da peça deve ser maior que zero.");
        }
        this.preco = preco;
    }
    public String getCor() { return cor; }
    public void setCor(String cor) {
        if (cor == null || cor.isBlank()) {
            throw new RegraDeNegocioException("Cor da peça é obrigatória.");
        }
        this.cor = cor.trim();
    }
    public int getTamanho() { return tamanho; }
    public void setTamanho(int tamanho) {
        if (tamanho <= 0) {
            throw new RegraDeNegocioException("Tamanho da peça deve ser maior que zero.");
        }
        this.tamanho = tamanho;
    }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) {
            throw new RegraDeNegocioException("Tipo da peça é obrigatório.");
        }
        this.tipo = tipo.trim();
    }
    public Disponibilidade getDisponibilidade() { return disponibilidade; }
    public void setDisponibilidade(Disponibilidade disponibilidade) {
        if (disponibilidade == null) {
            throw new RegraDeNegocioException("Disponibilidade da peça é obrigatória.");
        }
        this.disponibilidade = disponibilidade;
    }
}