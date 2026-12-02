package entity;

import enums.Cargo;

public class Cliente extends Usuario {
    public Cliente() {
        super.setCargo(Cargo.CLIENTE);
    }
    public Cliente(String id, String nome, String senha) {
        super(id, nome, senha, Cargo.CLIENTE);
    }

    @Override
    public Cargo getCargo() {
        return Cargo.CLIENTE;
    }
    @Override
    public boolean podeAgendar() {
        return true;
    }
}