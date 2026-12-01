package service;

import dto.ProdutoRequest;
import entity.Produto;
import entity.Usuario;
import exception.AcessoNegadoException;
import exception.RecursoNaoEncontradoException;
import exception.RegraDeNegocioException;
import repository.IAgendamentoRepository;
import repository.ILocacaoRepository;
import repository.IProdutoRepository;
import repository.Imp.UsuarioRepository;

public class EstoqueService {
    private final UsuarioRepository usuarioRepository;
    private final IProdutoRepository produtoRepository;
    private final ILocacaoRepository locacaoRepository;
    private final IAgendamentoRepository agendamentoRepository;

    public EstoqueService(ILocacaoRepository locacaoRepository,
                          UsuarioRepository usuarioRepository,
                          IProdutoRepository produtoRepository,
                          IAgendamentoRepository agendamentoRepository) {
        this.locacaoRepository = locacaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.produtoRepository = produtoRepository;
        this.agendamentoRepository = agendamentoRepository;
    }
    public Produto cadastrarProduto(ProdutoRequest request, String idFuncionario) {
        Usuario usuario = usuarioRepository.buscarPorId(idFuncionario);
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!usuario.podeGerenciarPecas()) {
            throw new AcessoNegadoException(usuario.getPerfil() + " não pode cadastrar peças");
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
        Produto produto = new Produto(request);
        produtoRepository.save(produto);
        return produto;
    }
    public void excluirPeca(String id, String idFuncionario) {
        Usuario usuario = usuarioRepository.buscarPorId(idFuncionario);
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!usuario.podeGerenciarPecas()) {
            throw new AcessoNegadoException(usuario.getPerfil() + " não pode excluir peças");
        }
        produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada"));

        if (locacaoRepository.existsAtivaByProdutoId(id)) {
            throw new RegraDeNegocioException("Não é possível excluir peça com locações ativas");
        }
        if (agendamentoRepository.existsAtivoByProdutoId(id)) {
            throw new RegraDeNegocioException("Não é possível excluir peça com agendamento ativo");
        }
        produtoRepository.deleteById(id);
    }
    public void modificarPeca(String id, ProdutoRequest request, String idFuncionario) {
        Usuario usuario = usuarioRepository.buscarPorId(idFuncionario);
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!usuario.podeGerenciarPecas()) {
            throw new AcessoNegadoException(usuario.getPerfil() + " não pode alterar peças");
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