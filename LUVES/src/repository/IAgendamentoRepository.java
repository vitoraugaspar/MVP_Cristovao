package repository;

import entity.Agendamento;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IAgendamentoRepository {
    void save(Agendamento agendamento);
    Optional<Agendamento> findById(String idAgendamento);
    List<Agendamento> findAll();
    List<Agendamento> findByClienteId(String idCliente);
    boolean existsAtivoByDataAndHora(LocalDate data, LocalTime hora);
    boolean existsAtivoByClienteIdAndData(String idCliente, LocalDate data);
    boolean existsAtivoByProdutoId(String idProduto);
}
