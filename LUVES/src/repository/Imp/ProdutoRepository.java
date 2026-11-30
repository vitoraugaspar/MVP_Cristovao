package repository.Imp;

import dto.ProdutoRequest;
import entity.Produto;
import enums.Disponibilidade;
import repository.IProdutoRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProdutoRepository implements IProdutoRepository {
    private static final Path ARQUIVO = Paths.get("dados", "produtos.txt");
    private static final String SEPARADOR = ";";
    @Override
    public Produto save(Produto produto) {
        List<Produto> produtos = carregar();
        boolean atualizado = false;
        for (int i = 0; i < produtos.size(); i++) {
            if (produtos.get(i).getId().equals(produto.getId())) {
                produtos.set(i, produto);
                atualizado = true;
                break;
            }
        }
        if (!atualizado) {
            produtos.add(produto);
        }
        gravar(produtos);
    return produto;
    }
    @Override
    public List<Produto> findAll() {
        return carregar();
    }
    @Override
    public Optional<Produto> findById(String id) {
        for (Produto produto : carregar()) {
            if (produto.getId().equals(id)) {
                return Optional.of(produto);
            }
        }
        return Optional.empty();
    }
    @Override
    public void deleteById(String idProduto) {
        List<Produto> produtos = carregar();
        produtos.removeIf(produto -> produto.getId().equals(idProduto));
        gravar(produtos);
    }
    private List<Produto> carregar() {
        List<Produto> produtos = new ArrayList<>();
        if (!Files.exists(ARQUIVO)) {
            return produtos;
        }
        try {
            List<String> linhas = Files.readAllLines(ARQUIVO, StandardCharsets.UTF_8);
            for (String linha : linhas) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] campos = linha.split(SEPARADOR, -1);
                String id = campos[0];
                String nome = campos[1];
                double preco = Double.parseDouble(campos[2]);
                String cor = campos[3];
                int tamanho = Integer.parseInt(campos[4]);
                String tipo = campos[5];
                Disponibilidade disponibilidade = Disponibilidade.valueOf(campos[6]);
                ProdutoRequest request = new ProdutoRequest(nome, preco, cor, tamanho, tipo, disponibilidade);
                Produto produto = new Produto(request);
                produto.setId(id);
                produtos.add(produto);
            }
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler o arquivo de produtos");
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
            throw new RuntimeException("Arquivo de produtos está em formato inválido");
        }
        return produtos;
    }
    private void gravar(List<Produto> produtos) {
        List<String> linhas = new ArrayList<>();
        for (Produto produto : produtos) {
            String linha = produto.getId()
                    + SEPARADOR + limpar(produto.getNome())
                    + SEPARADOR + produto.getPreco()
                    + SEPARADOR + limpar(produto.getCor())
                    + SEPARADOR + produto.getTamanho()
                    + SEPARADOR + limpar(produto.getTipo())
                    + SEPARADOR + produto.getDisponibilidade().name();
            linhas.add(linha);
        }
        try {
            Files.createDirectories(ARQUIVO.getParent());
            Files.write(ARQUIVO, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao gravar o arquivo de produtos");
        }
    }
    private String limpar(String texto) {
        return texto.replace(SEPARADOR, ",").replace("\n", " ").replace("\r", " ");
    }
}