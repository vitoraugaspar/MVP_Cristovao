package service;

import entity.Produto;
import exception.RecursoNaoEncontradoException;
import repository.IProdutoRepository;
import repository.Imp.UsuarioRepository;

import java.util.List;
import java.util.UUID;

public class CatalogoService {
    private final UsuarioRepository usuarioRepository;
    private final IProdutoRepository produtoRepository;

    public CatalogoService(
            UsuarioRepository usuarioRepository,
            IProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
        this.usuarioRepository = usuarioRepository;
    }
    public List<Produto> buscarPecas() {
        return produtoRepository.findAll();
    }
    public Produto buscarProduto(String idProduto) {
        return produtoRepository.findById(idProduto)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada"));
    }
}
