package entity;
import utils.GeradorID;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.io.IOException;
import java.util.List;


public class Usuario {

    private String nome;
    private String senha;
    private String id;
    private String cargo;

    public Usuario() {
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }


    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }


    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public Usuario(String nome, String senha) {
        this.id = GeradorID.gerarID();
        this.nome = nome;
        this.senha = senha;
        this.cargo = definirCargo(nome);
    }

    public Usuario(String id, String nome, String senha, String cargo) {
        this.id = id;
        this.nome = nome;
        this.senha = senha;
        this.cargo = cargo;
    }

    public String definirCargo(String cargo) {

        if (nome.equalsIgnoreCase("Mariana Marques")) {
            return "proprietario";
        }
        return "cliente";
    }

    public boolean podeGerenciarPecas()        { return false; }
    public boolean podeGerenciarFuncionarios() { return false; }
    public boolean podeAtenderAgendamentos()   { return false; }
    public boolean podeVisualizarContratos()   { return false; }
    public boolean podeAgendar()               { return false; }

    public String getPerfil() {
        return null;
    }
    public String toLine() {
        return id + ";" + limpar(nome) + ";" + limpar(senha) + ";" + cargo;
    }
    private String limpar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace(";", ",").replace("\n", " ").replace("\r", " ");
    }

}


















