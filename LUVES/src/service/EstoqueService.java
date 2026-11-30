package service;

import dto.ProdutoRequest;
import entity.Produto;
import entity.Usuario;
import enums.Cargo;
import exception.AcessoNegadoException;
import exception.RecursoNaoEncontradoException;
import exception.RegraDeNegocioException;
import repository.ILocacaoRepository;
import repository.IProdutoRepository;
import repository.Imp.UsuarioRepository;

import java.util.UUID;

public class EstoqueService {
    private final UsuarioRepository usuarioRepository;
    private final IProdutoRepository produtoRepository;
    private final ILocacaoRepository locacaoRepository;
    public EstoqueService(ILocacaoRepository locacaoRepository,
                            UsuarioRepository usuarioRepository,
                          IProdutoRepository produtoRepository ){
        this.locacaoRepository = locacaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.produtoRepository = produtoRepository;
    }
    public Produto cadastrarProduto(ProdutoRequest request, String idFuncionario) throws Exception {
       Usuario usuario = usuarioRepository.buscarPorId(idFuncionario);
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Funcionário não encontrado");
        }
        if(usuario.getCargo().equals("cliente")){
            throw new AcessoNegadoException("Apenas o proprietário pode cadastrar peças");
        }
        Produto produto = new Produto(request);
        return produtoRepository.save(produto);
    }
    public void excluirPeca(String id, String idFuncionario) {
        Usuario usuario = usuarioRepository.buscarPorId(idFuncionario);
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Funcionário não encontrado");
        }
        if (usuario.getCargo().equals("cliente")) {
            throw new AcessoNegadoException("Apenas o proprietário pode excluir peças");
        }
        produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada"));

        if (locacaoRepository.existsAtivaByProdutoId(id)) {
            throw new RegraDeNegocioException("Não é possível excluir peça com locações ativas");
        }
        produtoRepository.deleteById(id);
    }
    public void modificarPeca(String id, ProdutoRequest request, String idFuncionario) {
        Usuario usuario = usuarioRepository.buscarPorId(idFuncionario);
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Funcionário não encontrado");
        }
        if (usuario.getCargo().equals("cliente")) {
            throw new AcessoNegadoException("Apenas o proprietário pode alterar peças");
        }
        if (request.getNome() == null || request.getNome().isBlank()) {
            throw new RegraDeNegocioException("Nome é obrigatório");
        }
        if (request.getTipo() == null || request.getTipo().isBlank()) {
            throw new RegraDeNegocioException("Tipo é obrigatório");
        }
        if (request.getCor() == null || request.getCor().isBlank()) {
            throw new RegraDeNegocioException("Cor é obrigatória");
        }
        if (request.getPreco() <= 0) {
            throw new RegraDeNegocioException("Preço deve ser maior que zero");
        }
        if (request.getTamanho() <= 0) {
            throw new RegraDeNegocioException("Tamanho deve ser maior que zero");
        }
        if (request.getDisponibilidade() == null) {
            throw new RegraDeNegocioException("Disponibilidade é obrigatória");
        }
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada"));
        produto.setNome(request.getNome());
        produto.setPreco(request.getPreco());
        produto.setCor(request.getCor());
        produto.setTamanho(request.getTamanho());
        produto.setTipo(request.getTipo());
        produto.setDisponibilidade(request.getDisponibilidade());
        produtoRepository.save(produto);
    }
}
