package repository.Imp;

import entity.Agendamento;
import enums.StatusAgendamento;
import repository.IAgendamentoRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class AgendamentoRepository implements IAgendamentoRepository {
    private static final Path ARQUIVO = Paths.get("dados", "agendamentos.txt");
    private static final String SEPARADOR = ";";
    private static final String SEPARADOR_PECAS = ",";
    private static final DateTimeFormatter FORMATADOR_DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATADOR_DATA_HORA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Override
    public void save(Agendamento agendamento) {
        List<Agendamento> listaAgendamentos = carregar();
        boolean atualizado = false;
        for (int indice = 0; indice < listaAgendamentos.size(); indice++) {
            if (listaAgendamentos.get(indice).getId().equals(agendamento.getId())) {
                listaAgendamentos.set(indice, agendamento);
                atualizado = true;
                break;
            }
        }
        if (!atualizado) {
            listaAgendamentos.add(agendamento);
        }
        gravar(listaAgendamentos);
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
        List<Agendamento> agendamentosPorCliente = new ArrayList<>();
        for (Agendamento agendamento : carregar()) {
            if (agendamento.getIdCliente().equals(idCliente)) {
                agendamentosPorCliente.add(agendamento);
            }
        }
        return agendamentosPorCliente;
    }
    @Override
    public boolean existsAtivoByDataAndHora(LocalDate data, LocalTime hora) {
        for (Agendamento agendamento : carregar()) {
            boolean agendamentoAtivo = agendamento.getStatus() != StatusAgendamento.CANCELADO;
            if (agendamentoAtivo && agendamento.getData().equals(data) && agendamento.getHora().equals(hora)) {
                return true;
            }
        }
        return false;
    }
    @Override
    public boolean existsAtivoByClienteIdAndData(String idCliente, LocalDate data) {
        for (Agendamento agendamento : carregar()) {
            boolean agendamentoAtivo = agendamento.getStatus() != StatusAgendamento.CANCELADO;
            if (agendamentoAtivo && agendamento.getIdCliente().equals(idCliente) && agendamento.getData().equals(data)) {
                return true;
            }
        }
        return false;
    }
    @Override
    public boolean existsAtivoByProdutoId(String idProduto) {
        for (Agendamento agendamento : carregar()) {
            boolean agendamentoAtivo = agendamento.getStatus() != StatusAgendamento.CANCELADO;
            if (agendamentoAtivo && agendamento.getIdsProdutos().contains(idProduto)) {
                return true;
            }
        }
        return false;
    }
    private List<Agendamento> carregar() {
        List<Agendamento> listaAgendamentos = new ArrayList<>();
        if (!Files.exists(ARQUIVO)) {
            return listaAgendamentos;
        }
        try {
            List<String> linhasArquivo = Files.readAllLines(ARQUIVO, StandardCharsets.UTF_8);
            for (String linha : linhasArquivo) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] campos = linha.split(SEPARADOR, -1);
                String id = campos[0];
                String idCliente = campos[1];
                List<String> idsProdutos = new ArrayList<>();
                Collections.addAll(idsProdutos, campos[2].split(SEPARADOR_PECAS));
                LocalDate data = LocalDate.parse(campos[3], FORMATADOR_DATA_BR);
                LocalTime hora = LocalTime.parse(campos[4]);
                StatusAgendamento status = StatusAgendamento.valueOf(campos[5]);
                String idFuncionario = campos[6].isEmpty() ? null : campos[6];
                LocalDateTime dataCriacao = LocalDateTime.parse(campos[7], FORMATADOR_DATA_HORA_BR);

                listaAgendamentos.add(new Agendamento(id, idCliente, idsProdutos, data, hora,
                        status, idFuncionario, dataCriacao));
            }
        } catch (IOException excecao) {
            throw new RuntimeException("Erro ao ler o arquivo de agendamentos");
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException | DateTimeParseException excecao) {
            throw new RuntimeException("Arquivo de agendamentos está em formato inválido");
        }
        return listaAgendamentos;
    }
    private void gravar(List<Agendamento> listaAgendamentos) {
        List<String> linhasArquivo = new ArrayList<>();
        for (Agendamento agendamento : listaAgendamentos) {
            String idFuncionario = agendamento.getIdFuncionario() == null ? "" : agendamento.getIdFuncionario();
            String linha = agendamento.getId()
                    + SEPARADOR + agendamento.getIdCliente()
                    + SEPARADOR + String.join(SEPARADOR_PECAS, agendamento.getIdsProdutos())
                    + SEPARADOR + agendamento.getData().format(FORMATADOR_DATA_BR)
                    + SEPARADOR + agendamento.getHora()
                    + SEPARADOR + agendamento.getStatus().name()
                    + SEPARADOR + idFuncionario
                    + SEPARADOR + agendamento.getDataCriacao().format(FORMATADOR_DATA_HORA_BR);
            linhasArquivo.add(linha);
        }
        try {
            Files.createDirectories(ARQUIVO.getParent());
            Files.write(ARQUIVO, linhasArquivo, StandardCharsets.UTF_8);
        } catch (IOException excecao) {
            throw new RuntimeException("Erro ao gravar o arquivo de agendamentos");
        }
    }
}