package entity;

public class Cliente extends Usuario {
    @Override public boolean podeAgendar() { return true; }
    @Override public String getPerfil()    { return "Cliente"; }
}
