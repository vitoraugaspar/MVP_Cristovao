package entity;

import enums.StatusAgendamento;
import utils.GeradorID;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class Agendamento {
    private String id;
    private String idCliente;
    private List<String> idsProdutos;
    private LocalDate data;
    private LocalTime hora;
    private StatusAgendamento status;
    private String idFuncionario;
    private LocalDateTime dataCriacao;

    public Agendamento(String idCliente, List<String> idsProdutos, LocalDate data, LocalTime hora) {
        this(GeradorID.gerarID(), String.valueOf(idCliente), idsProdutos, data, hora,
                StatusAgendamento.PENDENTE, null, LocalDateTime.now());
    }
    public Agendamento(String id, String idCliente, List<String> idsProdutos, LocalDate data, LocalTime hora,
                       StatusAgendamento status, String idFuncionario, LocalDateTime dataCriacao) {
        this.id = id;
        this.idCliente = idCliente;
        this.idsProdutos = new ArrayList<>(idsProdutos);
        this.data = data;
        this.hora = hora;
        this.status = status;
        this.idFuncionario = idFuncionario;
        this.dataCriacao = dataCriacao;
    }
    public String getId() {
        return id;
    }
    public String getIdCliente() {
        return idCliente;
    }
    public List<String> getIdsProdutos() {
        return idsProdutos;
    }
    public LocalDate getData() {
        return data;
    }
    public LocalTime getHora() {
        return hora;
    }
    public StatusAgendamento getStatus() {
        return status;
    }
    public String getIdFuncionario() {
        return idFuncionario;
    }
    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }
    public void setStatus(StatusAgendamento status) {
        this.status = status;
    }
    public void setIdFuncionario(String idFuncionario) {
        this.idFuncionario = idFuncionario;
    }

}
