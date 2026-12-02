package service;

import dto.ProdutoRequest;
import dto.ProdutoResponse;
import entity.Produto;
import entity.Usuario;
import exception.AcessoNegadoException;
import exception.RecursoNaoEncontradoException;
import exception.RegraDeNegocioException;
import repository.IAgendamentoRepository;
import repository.ILocacaoRepository;
import repository.IProdutoRepository;
import repository.IUsuarioRepository;

public class EstoqueService {
    private final IUsuarioRepository usuarioRepository;
    private final IProdutoRepository produtoRepository;
    private final ILocacaoRepository locacaoRepository;
    private final IAgendamentoRepository agendamentoRepository;

    public EstoqueService(ILocacaoRepository locacaoRepository,
                          IUsuarioRepository usuarioRepository,
                          IProdutoRepository produtoRepository,
                          IAgendamentoRepository agendamentoRepository) {
        this.locacaoRepository = locacaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.produtoRepository = produtoRepository;
        this.agendamentoRepository = agendamentoRepository;
    }
    public ProdutoResponse cadastrarProduto(ProdutoRequest produtoRequest, String idFuncionario) {
        Usuario funcionario = usuarioRepository.buscarPorId(idFuncionario);
        if (funcionario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!funcionario.podeGerenciarPecas()) {
            throw new AcessoNegadoException(funcionario.getPerfil() + " não pode cadastrar peças");
        }

        Produto novoProduto = new Produto(produtoRequest);
        produtoRepository.save(novoProduto);
        return new ProdutoResponse(novoProduto);
    }
    public void excluirPeca(String idProduto, String idFuncionario) {
        Usuario funcionario = usuarioRepository.buscarPorId(idFuncionario);
        if (funcionario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!funcionario.podeGerenciarPecas()) {
            throw new AcessoNegadoException(funcionario.getPerfil() + " não pode excluir peças");
        }
        produtoRepository.findById(idProduto)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada"));

        if (locacaoRepository.existsAtivaByProdutoId(idProduto)) {
            throw new RegraDeNegocioException("Não é possível excluir peça com locações ativas");
        }
        if (agendamentoRepository.existsAtivoByProdutoId(idProduto)) {
            throw new RegraDeNegocioException("Não é possível excluir peça com agendamento ativo");
        }
        produtoRepository.deleteById(idProduto);
    }
    public void modificarPeca(String idProduto, ProdutoRequest produtoRequest, String idFuncionario) {
        Usuario funcionario = usuarioRepository.buscarPorId(idFuncionario);
        if (funcionario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!funcionario.podeGerenciarPecas()) {
            throw new AcessoNegadoException(funcionario.getPerfil() + " não pode alterar peças");
        }
        Produto produtoExistente = produtoRepository.findById(idProduto)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada"));
        produtoExistente.alterarDados(produtoRequest);
        produtoRepository.save(produtoExistente);
    }
}