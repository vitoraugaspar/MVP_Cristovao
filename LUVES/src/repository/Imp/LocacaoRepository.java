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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class LocacaoRepository implements ILocacaoRepository {
    private static final Path ARQUIVO = Paths.get("dados", "locacoes.txt");
    private static final String SEPARADOR = ";";
    @Override
    public boolean existsAtivaByProdutoId(String idProduto) {
        for (Locacao locacao : carregar()) {
            boolean mesmaPeca = locacao.getIdProduto().equals(idProduto);
            boolean ativa = locacao.getStatus() == StatusLocacao.PENDENTE
                    || locacao.getStatus() == StatusLocacao.CONFIRMADA;
            if (mesmaPeca && ativa) {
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
        List<Locacao> locacoes = carregar();

        boolean atualizado = false;
        for (int i = 0; i < locacoes.size(); i++) {
            if (locacoes.get(i).getId().equals(locacao.getId())) {
                locacoes.set(i, locacao);
                atualizado = true;
                break;
            }
        }
        if (!atualizado) {
            locacoes.add(locacao);
        }
        gravar(locacoes);
    }
    @Override
    public List<Locacao> findAll() {
        return carregar();
    }
    @Override
    public List<Locacao> findByClienteId(String idCliente) {
        List<Locacao> resultado = new ArrayList<>();
        for (Locacao locacao : carregar()) {
            if (locacao.getIdCliente().equals(idCliente)) {
                resultado.add(locacao);
            }
        }
        return resultado;
    }
    @Override
    public List<Locacao> findByStatus(StatusLocacao statusLocacao) {
        List<Locacao> resultado = new ArrayList<>();
        for (Locacao locacao : carregar()) {
            if (locacao.getStatus() == statusLocacao) {
                resultado.add(locacao);
            }
        }
        return resultado;
    }
    private List<Locacao> carregar() {
        List<Locacao> locacoes = new ArrayList<>();
        if (!Files.exists(ARQUIVO)) {
            return locacoes;
        }
        try {
            List<String> linhas = Files.readAllLines(ARQUIVO, StandardCharsets.UTF_8);
            for (String linha : linhas) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] campos = linha.split(SEPARADOR, -1);
                String id = campos[0];
                String idProduto = campos[1];
                String idCliente = campos[2];
                String idVendedor = campos[3].isEmpty() ? null : campos[3];
                double preco = Double.parseDouble(campos[4]);
                LocalDate dataEnvio = LocalDate.parse(campos[5]);
                LocalDate dataDevolucao = LocalDate.parse(campos[6]);
                StatusLocacao status = StatusLocacao.valueOf(campos[7]);
                LocalDateTime dataCriacao = LocalDateTime.parse(campos[8]);
                locacoes.add(new Locacao(id, idProduto, idCliente, idVendedor, preco,
                        dataEnvio, dataDevolucao, status, dataCriacao));
            }
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler o arquivo de locações");
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException | java.time.format.DateTimeParseException e) {
            throw new RuntimeException("Arquivo de locações está em formato inválido");
        }
        return locacoes;
    }
    private void gravar(List<Locacao> locacoes) {
        List<String> linhas = new ArrayList<>();
        for (Locacao locacao : locacoes) {
            String idVendedor = locacao.getIdVendedor() == null ? "" : locacao.getIdVendedor().toString();
            String linha = locacao.getId()
                    + SEPARADOR + locacao.getIdProduto()
                    + SEPARADOR + locacao.getIdCliente()
                    + SEPARADOR + idVendedor
                    + SEPARADOR + locacao.getPreco()
                    + SEPARADOR + locacao.getData_envio()
                    + SEPARADOR + locacao.getData_devolucao()
                    + SEPARADOR + locacao.getStatus().name()
                    + SEPARADOR + locacao.getData_criacao();
            linhas.add(linha);
        }
        try {
            Files.createDirectories(ARQUIVO.getParent());
            Files.write(ARQUIVO, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao gravar o arquivo de locações");
        }
    }
}