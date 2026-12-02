package dto;

import entity.Usuario;
import enums.Cargo;

public class UsuarioResponse {
    private final String id;
    private final String nome;
    private final Cargo cargo;
    private final Cargo perfil;

    public UsuarioResponse(Usuario usuario) {
        this.id = usuario.getId();
        this.nome = usuario.getNome();
        this.cargo = usuario.getCargo();
        this.perfil = usuario.getPerfil();
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public Cargo getCargo() { return cargo; }
    public Cargo getPerfil() { return perfil; }
}