package repository.Imp;

import entity.Locacao;
import enums.StatusLocacao;
import repository.ILocacaoRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LocacaoRepository implements ILocacaoRepository {
    private static final Path ARQUIVO = Paths.get("dados", "locacoes.txt");
    private static final String SEPARADOR = ";";
    private static final DateTimeFormatter FORMATADOR_DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATADOR_DATA_HORA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Override
    public boolean existsAtivaByProdutoId(String idProduto) {
        for (Locacao locacao : carregar()) {
            boolean mesmaPeca = locacao.getIdProduto().equals(idProduto);
            boolean locacaoAtiva = locacao.getStatus() == StatusLocacao.PENDENTE
                    || locacao.getStatus() == StatusLocacao.CONFIRMADA;
            if (mesmaPeca && locacaoAtiva) {
                return true;
            }
        }
        return false;
    }
    @Override
    public Optional<Locacao> findById(String idLocacao) {
        for (Locacao locacao : carregar()) {
            if (locacao.getId().equals(idLocacao)) {
                return Optional.of(locacao);
            }
        }
        return Optional.empty();
    }
    @Override
    public void save(Locacao locacao) {
        List<Locacao> listaLocacoes = carregar();
        boolean atualizado = false;
        for (int indice = 0; indice < listaLocacoes.size(); indice++) {
            if (listaLocacoes.get(indice).getId().equals(locacao.getId())) {
                listaLocacoes.set(indice, locacao);
                atualizado = true;
                break;
            }
        }
        if (!atualizado) {
            listaLocacoes.add(locacao);
        }
        gravar(listaLocacoes);
    }
    @Override
    public List<Locacao> findAll() {
        return carregar();
    }
    @Override
    public List<Locacao> findByClienteId(String idCliente) {
        List<Locacao> locacoesPorCliente = new ArrayList<>();
        for (Locacao locacao : carregar()) {
            if (locacao.getIdCliente().equals(idCliente)) {
                locacoesPorCliente.add(locacao);
            }
        }
        return locacoesPorCliente;
    }
    @Override
    public List<Locacao> findByStatus(StatusLocacao statusLocacao) {
        List<Locacao> locacoesPorStatus = new ArrayList<>();
        for (Locacao locacao : carregar()) {
            if (locacao.getStatus() == statusLocacao) {
                locacoesPorStatus.add(locacao);
            }
        }
        return locacoesPorStatus;
    }
    private List<Locacao> carregar() {
        List<Locacao> listaLocacoes = new ArrayList<>();
        if (!Files.exists(ARQUIVO)) {
            return listaLocacoes;
        }
        try {
            List<String> linhasArquivo = Files.readAllLines(ARQUIVO, StandardCharsets.UTF_8);
            for (String linha : linhasArquivo) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] campos = linha.split(SEPARADOR, -1);
                String id = campos[0];
                String idProduto = campos[1];
                String idCliente = campos[2];
                String idVendedor = campos[3].isEmpty() ? null : campos[3];
                double preco = Double.parseDouble(campos[4]);
                LocalDate dataEnvio = LocalDate.parse(campos[5], FORMATADOR_DATA_BR);
                LocalDate dataDevolucao = LocalDate.parse(campos[6], FORMATADOR_DATA_BR);
                StatusLocacao status = StatusLocacao.valueOf(campos[7]);
                LocalDateTime dataCriacao = LocalDateTime.parse(campos[8], FORMATADOR_DATA_HORA_BR);

                listaLocacoes.add(new Locacao(id, idProduto, idCliente, idVendedor, preco,
                        dataEnvio, dataDevolucao, status, dataCriacao));
            }
        } catch (IOException excecao) {
            throw new RuntimeException("Erro ao ler o arquivo de locações");
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException | DateTimeParseException excecao) {
            throw new RuntimeException("Arquivo de locações está em formato inválido");
        }
        return listaLocacoes;
    }
    private void gravar(List<Locacao> listaLocacoes) {
        List<String> linhasArquivo = new ArrayList<>();
        for (Locacao locacao : listaLocacoes) {
            String idVendedor = locacao.getIdVendedor() == null ? "" : locacao.getIdVendedor();
            String linha = locacao.getId()
                    + SEPARADOR + locacao.getIdProduto()
                    + SEPARADOR + locacao.getIdCliente()
                    + SEPARADOR + idVendedor
                    + SEPARADOR + locacao.getPreco()
                    + SEPARADOR + locacao.getDataEnvio().format(FORMATADOR_DATA_BR)
                    + SEPARADOR + locacao.getDataDevolucao().format(FORMATADOR_DATA_BR)
                    + SEPARADOR + locacao.getStatus().name()
                    + SEPARADOR + locacao.getDataCriacao().format(FORMATADOR_DATA_HORA_BR);
            linhasArquivo.add(linha);
        }
        try {
            Files.createDirectories(ARQUIVO.getParent());
            Files.write(ARQUIVO, linhasArquivo, StandardCharsets.UTF_8);
        } catch (IOException excecao) {
            throw new RuntimeException("Erro ao gravar o arquivo de locações");
        }
    }
}