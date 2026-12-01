package entity;

public class Colaborador extends Usuario {
    @Override public boolean podeAtenderAgendamentos() { return true; }
    @Override public String getPerfil()                { return "Funcionário"; }
}
