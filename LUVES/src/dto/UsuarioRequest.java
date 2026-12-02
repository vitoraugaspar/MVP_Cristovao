package dto;

import enums.Cargo;

public class UsuarioRequest {
    private String nome;
    private String senha;
    private Cargo cargo;

    public UsuarioRequest(String nome, String senha) {
        this.nome = nome;
        this.senha = senha;
    }
    public UsuarioRequest(String nome, String senha, Cargo cargo) {
        this.nome = nome;
        this.senha = senha;
        this.cargo = cargo;
    }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public Cargo getCargo() { return cargo; }
    public void setCargo(Cargo cargo) { this.cargo = cargo; }
}