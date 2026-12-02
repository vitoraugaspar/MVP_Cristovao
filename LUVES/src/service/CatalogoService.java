package service;

import dto.ProdutoResponse;
import entity.Produto;
import exception.RecursoNaoEncontradoException;
import repository.IProdutoRepository;
import repository.IUsuarioRepository;
import java.util.ArrayList;
import java.util.List;

public class CatalogoService {
    private final IUsuarioRepository usuarioRepository;
    private final IProdutoRepository produtoRepository;

    public CatalogoService(IUsuarioRepository usuarioRepository,
                           IProdutoRepository produtoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.produtoRepository = produtoRepository;
    }
    public List<ProdutoResponse> buscarPecas() {
        List<ProdutoResponse> respostas = new ArrayList<>();
        for (Produto produto : produtoRepository.findAll()) {
            respostas.add(new ProdutoResponse(produto));
        }
        return respostas;
    }
    public ProdutoResponse buscarProduto(String idProduto) {
        Produto produto = produtoRepository.findById(idProduto)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada"));
        return new ProdutoResponse(produto);
    }
}