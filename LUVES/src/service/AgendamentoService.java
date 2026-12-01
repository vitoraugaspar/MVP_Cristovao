package service;

import entity.Agendamento;
import entity.Produto;
import entity.Usuario;
import enums.Disponibilidade;
import enums.StatusAgendamento;
import exception.AcessoNegadoException;
import exception.RecursoNaoEncontradoException;
import exception.RegraDeNegocioException;
import repository.IAgendamentoRepository;
import repository.IProdutoRepository;
import repository.Imp.UsuarioRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class AgendamentoService {
    private static final int MAX_PECAS = 3;
    private final IAgendamentoRepository agendamentoRepository;
    private final IProdutoRepository produtoRepository;
    private final UsuarioRepository usuarioRepository;

    public AgendamentoService(IAgendamentoRepository agendamentoRepository,
                              IProdutoRepository produtoRepository,
                              UsuarioRepository usuarioRepository) {
        this.agendamentoRepository = agendamentoRepository;
        this.produtoRepository = produtoRepository;
        this.usuarioRepository = usuarioRepository;
    }
    public Agendamento agendar(String idCliente, List<String> idsProdutos, LocalDate data, LocalTime hora) {
        Usuario usuario = usuarioRepository.buscarPorId(idCliente);
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!usuario.podeAgendar()) {
            throw new AcessoNegadoException(usuario.getPerfil() + " não pode fazer agendamentos");
        }
        if (idsProdutos == null || idsProdutos.isEmpty()) {
            throw new RegraDeNegocioException("Escolha pelo menos 1 peça");
        }
        if (idsProdutos.size() > MAX_PECAS) {
            throw new RegraDeNegocioException("Só é possível agendar até " + MAX_PECAS + " peças");
        }
        if (new HashSet<>(idsProdutos).size() != idsProdutos.size()) {
            throw new RegraDeNegocioException("A mesma peça foi escolhida mais de uma vez");
        }
        if (data == null || hora == null) {
            throw new RegraDeNegocioException("Data e horário são obrigatórios");
        }
        if (LocalDateTime.of(data, hora).isBefore(LocalDateTime.now())) {
            throw new RegraDeNegocioException("Não é possível agendar em data/horário passado");
        }
        if (agendamentoRepository.existsAtivoByClienteIdAndData(idCliente, data)) {
            throw new RegraDeNegocioException("O cliente já tem um agendamento neste dia");
        }
        if (agendamentoRepository.existsAtivoByDataAndHora(data, hora)) {
            throw new RegraDeNegocioException("Este horário já está ocupado");
        }
        List<Produto> produtosParaAlugar = new ArrayList<>();
        for (String idProduto : idsProdutos) {
            Produto produto = produtoRepository.findById(idProduto)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada"));
            if (produto.getDisponibilidade() != Disponibilidade.DISPONIVEL) {
                throw new RegraDeNegocioException("Peça indisponível");
            }
            produtosParaAlugar.add(produto);
        }
        for (Produto produto : produtosParaAlugar) {
            produto.setDisponibilidade(Disponibilidade.INDISPONIVEL);
            produtoRepository.save(produto);
        }

        Agendamento agendamento = new Agendamento(idCliente, idsProdutos, data, hora);
        agendamentoRepository.save(agendamento);
        return agendamento;
    }
    public void confirmar(String idAgendamento, String idFuncionario) {
        Usuario usuario = usuarioRepository.buscarPorId(idFuncionario);
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!usuario.podeAtenderAgendamentos()) {
            throw new AcessoNegadoException(usuario.getPerfil() + " não pode confirmar agendamentos");
        }
        Agendamento agendamento = agendamentoRepository.findById(idAgendamento)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento não encontrado"));
        if (agendamento.getStatus() != StatusAgendamento.PENDENTE) {
            throw new RegraDeNegocioException("Apenas agendamentos pendentes podem ser confirmados");
        }
        agendamento.setStatus(StatusAgendamento.CONFIRMADO);
        agendamento.setIdFuncionario(idFuncionario);
        agendamentoRepository.save(agendamento);
    }
    public void cancelar(String idAgendamento, String idFuncionario) {
        Usuario usuario = usuarioRepository.buscarPorId(idFuncionario);
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!usuario.podeAtenderAgendamentos()) {
            throw new AcessoNegadoException(usuario.getPerfil() + " não pode cancelar agendamentos");
        }
        Agendamento agendamento = agendamentoRepository.findById(idAgendamento)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento não encontrado"));
        if (agendamento.getStatus() == StatusAgendamento.CANCELADO) {
            throw new RegraDeNegocioException("Este agendamento já está cancelado");
        }
        for (String idProduto : agendamento.getIdsProdutos()) {
            Produto produto = produtoRepository.findById(idProduto).orElse(null);
            if (produto != null && produto.getDisponibilidade() == Disponibilidade.INDISPONIVEL) {
                produto.setDisponibilidade(Disponibilidade.DISPONIVEL);
                produtoRepository.save(produto);
            }
        }
        agendamento.setStatus(StatusAgendamento.CANCELADO);
        agendamento.setIdFuncionario(idFuncionario);
        agendamentoRepository.save(agendamento);
    }
    public List<Agendamento> listarTodos(String idFuncionario) {
        Usuario usuario = usuarioRepository.buscarPorId(idFuncionario);
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!usuario.podeAtenderAgendamentos()) {
            throw new AcessoNegadoException(usuario.getPerfil() + " não pode listar todos os agendamentos");
        }
        return agendamentoRepository.findAll();
    }
    public List<Agendamento> listarDoCliente(String idCliente) {
        Usuario usuario = usuarioRepository.buscarPorId(idCliente);
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!usuario.podeAgendar()) {
            throw new AcessoNegadoException(usuario.getPerfil() + " não possui agendamentos próprios");
        }
        return agendamentoRepository.findByClienteId(idCliente);
    }
    public Agendamento buscarPorId(String idAgendamento) {
        return agendamentoRepository.findById(idAgendamento)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento não encontrado"));
    }
}