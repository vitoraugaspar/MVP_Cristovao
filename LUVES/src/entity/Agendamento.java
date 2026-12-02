package entity;

import enums.StatusAgendamento;
import exception.RegraDeNegocioException;
import utils.GeradorID;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

public class Agendamento {
    public static final int MAXIMO_PECAS = 3;
    private String id;
    private String idCliente;
    private List<String> idsProdutos;
    private LocalDate data;
    private LocalTime hora;
    private StatusAgendamento status;
    private String idFuncionario;
    private LocalDateTime dataCriacao;

    public Agendamento(String idCliente, List<String> idsProdutos, LocalDate data, LocalTime hora) {
        if (idCliente == null || idCliente.isBlank()) {
            throw new RegraDeNegocioException("Cliente é obrigatório para o agendamento.");
        }
        validarPecas(idsProdutos);
        validarDataHoraFutura(data, hora);
        this.id = GeradorID.gerarID();
        this.idCliente = idCliente;
        this.idsProdutos = new ArrayList<>(idsProdutos);
        this.data = data;
        this.hora = hora;
        this.status = StatusAgendamento.PENDENTE;
        this.idFuncionario = null;
        this.dataCriacao = LocalDateTime.now();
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

    public void confirmar(String idFuncionario) {
        if (idFuncionario == null || idFuncionario.isBlank()) {
            throw new RegraDeNegocioException("Funcionário responsável é obrigatório.");
        }
        if (this.status != StatusAgendamento.PENDENTE) {
            throw new RegraDeNegocioException("Apenas agendamentos pendentes podem ser confirmados.");
        }
        this.status = StatusAgendamento.CONFIRMADO;
        this.idFuncionario = idFuncionario;
    }
    public void cancelar(String idFuncionario) {
        if (idFuncionario == null || idFuncionario.isBlank()) {
            throw new RegraDeNegocioException("Funcionário responsável é obrigatório.");
        }
        if (this.status == StatusAgendamento.CANCELADO) {
            throw new RegraDeNegocioException("Este agendamento já está cancelado.");
        }
        this.status = StatusAgendamento.CANCELADO;
        this.idFuncionario = idFuncionario;
    }
    private void validarPecas(List<String> idsProdutos) {
        if (idsProdutos == null || idsProdutos.isEmpty()) {
            throw new RegraDeNegocioException("Escolha pelo menos 1 peça.");
        }
        if (idsProdutos.size() > MAXIMO_PECAS) {
            throw new RegraDeNegocioException("Só é possível agendar até " + MAXIMO_PECAS + " peças.");
        }
        if (new HashSet<>(idsProdutos).size() != idsProdutos.size()) {
            throw new RegraDeNegocioException("A mesma peça foi escolhida mais de uma vez.");
        }
    }
    private void validarDataHoraFutura(LocalDate data, LocalTime hora) {
        if (data == null || hora == null) {
            throw new RegraDeNegocioException("Data e horário são obrigatórios.");
        }
        if (LocalDateTime.of(data, hora).isBefore(LocalDateTime.now())) {
            throw new RegraDeNegocioException("Não é possível agendar em data/horário passado.");
        }
    }
    public String getId() { return id; }
    public String getIdCliente() { return idCliente; }
    public List<String> getIdsProdutos() { return Collections.unmodifiableList(idsProdutos); }
    public LocalDate getData() { return data; }
    public LocalTime getHora() { return hora; }
    public StatusAgendamento getStatus() { return status; }
    public String getIdFuncionario() { return idFuncionario; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
}