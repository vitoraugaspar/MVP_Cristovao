package entity;

import enums.Cargo;

public class Proprietario extends Colaborador {
    public Proprietario() {
        super.setCargo(Cargo.PROPRIETARIO);
    }
    public Proprietario(String id, String nome, String senha) {
        super(id, nome, senha, Cargo.PROPRIETARIO);
    }

    @Override
    public Cargo getCargo() {
        return Cargo.PROPRIETARIO;
    }
    @Override
    public boolean podeAtenderAgendamentos()   { return false; }
    @Override
    public boolean podeGerenciarPecas()        { return true; }
    @Override
    public boolean podeGerenciarFuncionarios() { return true; }
    @Override
    public boolean podeVisualizarContratos()   { return true; }
}