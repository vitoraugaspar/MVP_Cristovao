package dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AgendamentoRequest {
    private String idCliente;
    private List<String> idsProdutos;
    private LocalDate data;
    private LocalTime hora;

    public AgendamentoRequest(String idCliente, List<String> idsProdutos, LocalDate data, LocalTime hora) {
        this.idCliente = idCliente;
        this.idsProdutos = idsProdutos;
        this.data = data;
        this.hora = hora;
    }

    public String getIdCliente() { return idCliente; }
    public void setIdCliente(String idCliente) { this.idCliente = idCliente; }
    public List<String> getIdsProdutos() { return idsProdutos; }
    public void setIdsProdutos(List<String> idsProdutos) { this.idsProdutos = idsProdutos; }
    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }
    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }
}