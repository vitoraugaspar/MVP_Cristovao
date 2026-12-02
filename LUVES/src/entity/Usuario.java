package entity;

import enums.Cargo;
import exception.RegraDeNegocioException;
import utils.GeradorID;

public class Usuario {
    private String nome;
    private String senha;
    private String id;
    private Cargo cargo;

    public Usuario() {
    }
    public Usuario(String nome, String senha) {
        this.id = GeradorID.gerarID();
        setNome(nome);
        setSenha(senha);
        this.cargo = definirCargo(this.nome);
    }
    public Usuario(String id, String nome, String senha, Cargo cargo) {
        this.id = id;
        setNome(nome);
        setSenha(senha);
        this.cargo = cargo != null ? cargo : Cargo.CLIENTE;
    }

    public static Cargo parseCargo(String valor) {
        if (valor == null || valor.isBlank()) {
            return Cargo.CLIENTE;
        }
        String normalizado = valor.trim().toUpperCase();
        if (normalizado.equals("FUNCIONARIO")) {
            return Cargo.COLABORADOR;
        }
        try {
            return Cargo.valueOf(normalizado);
        } catch (IllegalArgumentException excecao) {
            return Cargo.CLIENTE;
        }
    }
    public static Usuario criarPorCargo(String id, String nome, String senha, Cargo cargo) {
        if (cargo == null) {
            return new Cliente(id, nome, senha);
        }
        return switch (cargo) {
            case PROPRIETARIO -> new Proprietario(id, nome, senha);
            case COLABORADOR  -> new Colaborador(id, nome, senha);
            case CLIENTE      -> new Cliente(id, nome, senha);
        };
    }
    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new RegraDeNegocioException("O nome do usuário é obrigatório.");
        }
        this.nome = nome.trim();
    }
    public String getSenha() { return senha; }
    public void setSenha(String senha) {
        if (senha == null || senha.length() != 4 || !senha.chars().allMatch(Character::isDigit)) {
            throw new RegraDeNegocioException("A senha deve conter exatamente 4 dígitos numéricos.");
        }
        this.senha = senha;
    }
    public boolean senhaConfere(String senhaInformada) {
        return senhaInformada != null && this.senha.equals(senhaInformada);
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Cargo getCargo() { return cargo; }
    public void setCargo(Cargo cargo) { this.cargo = cargo; }
    public Cargo getPerfil() {
        return getCargo();
    }
    public Cargo definirCargo(String nomeUsuario) {
        if (nomeUsuario != null && nomeUsuario.equalsIgnoreCase("Mariana Marques")) {
            return Cargo.PROPRIETARIO;
        }
        return Cargo.CLIENTE;
    }
    public boolean podeGerenciarPecas()        { return false; }
    public boolean podeGerenciarFuncionarios() { return false; }
    public boolean podeAtenderAgendamentos()   { return false; }
    public boolean podeVisualizarContratos()   { return false; }
    public boolean podeAgendar()               { return false; }
    public String toLine() {
        return id + ";" + limpar(nome) + ";" + limpar(senha) + ";" + getCargo().name();
    }
    private String limpar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace(";", ",").replace("\n", " ").replace("\r", " ");
    }
}