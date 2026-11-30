package repository.Imp;

import entity.Agendamento;
import enums.StatusAgendamento;
import repository.IAgendamentoRepository;
import utils.GeradorID;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AgendamentoRepository implements IAgendamentoRepository {
    private static final Path ARQUIVO = Paths.get("dados", "agendamentos.txt");
    private static final String SEPARADOR = ";";
    private static final String SEPARADOR_PECAS = ",";

    @Override
    public void save(Agendamento agendamento) {
        List<Agendamento> agendamentos = carregar();
        boolean atualizado = false;
        for (int i = 0; i < agendamentos.size(); i++) {
            if (agendamentos.get(i).getId().equals(agendamento.getId())) {
                agendamentos.set(i, agendamento);
                atualizado = true;
                break;
            }
        }
        if (!atualizado) {
            agendamentos.add(agendamento);
        }
        gravar(agendamentos);
    }
    @Override
    public Optional<Agendamento> findById(String idAgendamento) {
        for (Agendamento agendamento : carregar()) {
            if (agendamento.getId().equals(idAgendamento)) {
                return Optional.of(agendamento);
            }
        }
        return Optional.empty();
    }
    @Override
    public List<Agendamento> findAll() {

        return carregar();
    }
    @Override
    public List<Agendamento> findByClienteId(String idCliente) {
        List<Agendamento> resultado = new ArrayList<>();
        for (Agendamento agendamento : carregar()) {
            if (agendamento.getIdCliente().equals(idCliente)) {
                resultado.add(agendamento);
            }
        }
        return resultado;
    }
    @Override
    public boolean existsAtivoByDataAndHora(LocalDate data, LocalTime hora) {
        for (Agendamento agendamento : carregar()) {
            boolean ativo = agendamento.getStatus() != StatusAgendamento.CANCELADO;
            if (ativo && agendamento.getData().equals(data) && agendamento.getHora().equals(hora)) {
                return true;
            }
        }
        return false;
    }
    @Override
    public boolean existsAtivoByClienteIdAndData(String idCliente, LocalDate data) {
        for (Agendamento agendamento : carregar()) {
            boolean ativo = agendamento.getStatus() != StatusAgendamento.CANCELADO;
            if (ativo && agendamento.getIdCliente().equals(idCliente) && agendamento.getData().equals(data)) {
                return true;
            }
        }
        return false;
    }
    @Override
    public boolean existsAtivoByProdutoId(String idProduto) {
        for (Agendamento agendamento : carregar()) {
            boolean ativo = agendamento.getStatus() != StatusAgendamento.CANCELADO;
            if (ativo && agendamento.getIdsProdutos().contains(idProduto)) {
                return true;
            }
        }
        return false;
    }
    private List<Agendamento> carregar() {
        List<Agendamento> agendamentos = new ArrayList<>();
        if (!Files.exists(ARQUIVO)) {
            return agendamentos;
        }
        try {
            List<String> linhas = Files.readAllLines(ARQUIVO, StandardCharsets.UTF_8);
            for (String linha : linhas) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] campos = linha.split(SEPARADOR, -1);
                String id = campos[0];
                String idCliente = campos[1];
                List<String> idsProdutos = new ArrayList<>();
                for (String idPeca : campos[2].split(SEPARADOR_PECAS)) {
                    idsProdutos.add(idPeca);
                }
                LocalDate data = LocalDate.parse(campos[3]);
                LocalTime hora = LocalTime.parse(campos[4]);
                StatusAgendamento status = StatusAgendamento.valueOf(campos[5]);
                String idFuncionario = campos[6].isEmpty() ? null : campos[6];
                LocalDateTime dataCriacao = LocalDateTime.parse(campos[7]);
                agendamentos.add(new Agendamento(id, idCliente, idsProdutos, data, hora,
                        status, idFuncionario, dataCriacao));
            }
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler o arquivo de agendamentos");
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException | DateTimeParseException e) {
            throw new RuntimeException("Arquivo de agendamentos está em formato inválido");
        }
        return agendamentos;
    }
    private void gravar(List<Agendamento> agendamentos) {
        List<String> linhas = new ArrayList<>();
        for (Agendamento agendamento : agendamentos) {
            List<String> pecas = new ArrayList<>();
            for (String idPeca : agendamento.getIdsProdutos()) {
                pecas.add(idPeca.toString());
            }
            String idFuncionario = agendamento.getIdFuncionario() == null
                    ? "" : agendamento.getIdFuncionario().toString();

            String linha = agendamento.getId()
                    + SEPARADOR + agendamento.getIdCliente()
                    + SEPARADOR + String.join(SEPARADOR_PECAS, pecas)
                    + SEPARADOR + agendamento.getData()
                    + SEPARADOR + agendamento.getHora()
                    + SEPARADOR + agendamento.getStatus().name()
                    + SEPARADOR + idFuncionario
                    + SEPARADOR + agendamento.getDataCriacao();
            linhas.add(linha);
        }

        try {
            Files.createDirectories(ARQUIVO.getParent());
            Files.write(ARQUIVO, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao gravar o arquivo de agendamentos");
        }
    }
}
