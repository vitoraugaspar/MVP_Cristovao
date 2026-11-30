package service;

import entity.Locacao;
import entity.Produto;
import entity.Usuario;
import enums.Disponibilidade;
import enums.StatusLocacao;
import exception.AcessoNegadoException;
import exception.RecursoNaoEncontradoException;
import exception.RegraDeNegocioException;
import repository.ILocacaoRepository;
import repository.IProdutoRepository;
import repository.Imp.UsuarioRepository;

import java.util.List;
import java.util.UUID;

public class LocacaoService {
    private final ILocacaoRepository locacaoRepository;
    private final IProdutoRepository produtoRepository;
    private final UsuarioRepository usuarioRepository;
    public LocacaoService(ILocacaoRepository locacaoRepository,
                          IProdutoRepository produtoRepository,
                          UsuarioRepository usuarioRepository
                          ) {
        this.locacaoRepository = locacaoRepository;
        this.produtoRepository = produtoRepository;
        this.usuarioRepository = usuarioRepository;
    }
    public void confirmar(String idLocacao, String idFuncionario) {
        Usuario usuario = usuarioRepository.buscarPorId(idFuncionario);
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Funcionário não encontrado");
        }
        if (usuario.getCargo().equals("cliente")) {
            throw new AcessoNegadoException("Apenas funcionários podem confirmar agendamentos");
        }
        Locacao locacao = locacaoRepository.findById(idLocacao)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento não encontrado"));
        if (locacao.getStatus() != StatusLocacao.PENDENTE) {
            throw new RegraDeNegocioException("Apenas agendamentos pendentes podem ser confirmados");
        }
        Produto produto = produtoRepository.findById(locacao.getIdProduto())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada"));
        if (produto.getDisponibilidade() != Disponibilidade.DISPONIVEL) {
            throw new RegraDeNegocioException("A peça não está mais disponível");
        }
        produto.setDisponibilidade(Disponibilidade.ALUGADO);
        produtoRepository.save(produto);
        locacao.setStatus(StatusLocacao.CONFIRMADA);
        locacao.setIdVendedor(idFuncionario);
        locacaoRepository.save(locacao);
    }
    public void cancelar(String idLocacao, String idFuncionario) {
        Usuario usuario = usuarioRepository.buscarPorId(String.valueOf(idFuncionario));
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Funcionário não encontrado");
        }
        if (usuario.getCargo().equals("cliente")) {
            throw new AcessoNegadoException("Apenas funcionários podem cancelar agendamentos");
        }
        Locacao locacao = locacaoRepository.findById(idLocacao)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento não encontrado"));
        if (locacao.getStatus() != StatusLocacao.PENDENTE
                && locacao.getStatus() != StatusLocacao.CONFIRMADA) {
            throw new RegraDeNegocioException("Este agendamento não pode mais ser cancelado");
        }
        if (locacao.getStatus() == StatusLocacao.CONFIRMADA) {
            Produto produto = produtoRepository.findById(locacao.getIdProduto())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada"));
            if (produto.getDisponibilidade() == Disponibilidade.ALUGADO) {
                produto.setDisponibilidade(Disponibilidade.DISPONIVEL);
                produtoRepository.save(produto);
            }
        }
        locacao.setStatus(StatusLocacao.CANCELADA);
        locacao.setIdVendedor(idFuncionario);
        locacaoRepository.save(locacao);
    }
    public List<Locacao> listarAgendamentos(String idFuncionario) {
        Usuario usuario = usuarioRepository.buscarPorId(String.valueOf(idFuncionario));
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Funcionário não encontrado");
        }
        if (usuario.getCargo().equals("cliente")) {
            throw new AcessoNegadoException("Apenas funcionários podem listar agendamentos");
        }
        return locacaoRepository.findAll();
    }
    public List<Locacao> listarDoCliente(String idCliente) {
       Usuario usuario = usuarioRepository.buscarPorId(String.valueOf(idCliente));
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Funcionário não encontrado");
        }
        return locacaoRepository.findByClienteId(idCliente);
    }
}

