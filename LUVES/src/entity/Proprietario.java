package entity;

public class Proprietario extends Colaborador {
    @Override public boolean podeAtenderAgendamentos()   { return false; }
    @Override public boolean podeGerenciarPecas()        { return true; }
    @Override public boolean podeGerenciarFuncionarios() { return true; }
    @Override public boolean podeVisualizarContratos()   { return true; }
    @Override public String getPerfil()                  { return "Proprietário"; }
}
