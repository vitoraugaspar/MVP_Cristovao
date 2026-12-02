package entity;

import enums.Cargo;

public class Colaborador extends Usuario {
    public Colaborador() {
        super.setCargo(Cargo.COLABORADOR);
    }
    public Colaborador(String id, String nome, String senha) {
        super(id, nome, senha, Cargo.COLABORADOR);
    }
    protected Colaborador(String id, String nome, String senha, Cargo cargo) {
        super(id, nome, senha, cargo);
    }

    @Override
    public Cargo getCargo() {
        return Cargo.COLABORADOR;
    }
    @Override
    public boolean podeAtenderAgendamentos() {
        return true;
    }
}