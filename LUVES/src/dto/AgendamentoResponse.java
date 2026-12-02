package dto;

import entity.Agendamento;
import enums.StatusAgendamento;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AgendamentoResponse {
    private final String id;
    private final String nomeCliente;
    private final String nomeFuncionario;
    private final List<String> nomesPecas;
    private final LocalDate data;
    private final LocalTime hora;
    private final StatusAgendamento status;

    public AgendamentoResponse(Agendamento agendamento, String nomeCliente, String nomeFuncionario, List<String> nomesPecas) {
        this.id = agendamento.getId();
        this.nomeCliente = nomeCliente;
        this.nomeFuncionario = nomeFuncionario;
        this.nomesPecas = nomesPecas;
        this.data = agendamento.getData();
        this.hora = agendamento.getHora();
        this.status = agendamento.getStatus();
    }

    public String getId() { return id; }
    public String getNomeCliente() { return nomeCliente; }
    public String getNomeFuncionario() { return nomeFuncionario; }
    public List<String> getNomesPecas() { return nomesPecas; }
    public LocalDate getData() { return data; }
    public LocalTime getHora() { return hora; }
    public StatusAgendamento getStatus() { return status; }
}