package service;

import dto.AgendamentoRequest;
import dto.AgendamentoResponse;
import entity.Agendamento;
import entity.Produto;
import entity.Usuario;
import exception.AcessoNegadoException;
import exception.RecursoNaoEncontradoException;
import exception.RegraDeNegocioException;
import repository.IAgendamentoRepository;
import repository.IProdutoRepository;
import repository.IUsuarioRepository;
import java.util.ArrayList;
import java.util.List;

public class AgendamentoService {
    private final IAgendamentoRepository agendamentoRepository;
    private final IProdutoRepository produtoRepository;
    private final IUsuarioRepository usuarioRepository;

    public AgendamentoService(IAgendamentoRepository agendamentoRepository,
                              IProdutoRepository produtoRepository,
                              IUsuarioRepository usuarioRepository) {
        this.agendamentoRepository = agendamentoRepository;
        this.produtoRepository = produtoRepository;
        this.usuarioRepository = usuarioRepository;
    }
    public AgendamentoResponse agendar(AgendamentoRequest agendamentoRequest) {
        Usuario cliente = usuarioRepository.buscarPorId(agendamentoRequest.getIdCliente());
        if (cliente == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!cliente.podeAgendar()) {
            throw new AcessoNegadoException(cliente.getPerfil() + " não pode fazer agendamentos");
        }
        Agendamento novoAgendamento = new Agendamento(
                agendamentoRequest.getIdCliente(),
                agendamentoRequest.getIdsProdutos(),
                agendamentoRequest.getData(),
                agendamentoRequest.getHora()
        );
        if (agendamentoRepository.existsAtivoByClienteIdAndData(novoAgendamento.getIdCliente(), novoAgendamento.getData())) {
            throw new RegraDeNegocioException("O cliente já tem um agendamento neste dia");
        }
        if (agendamentoRepository.existsAtivoByDataAndHora(novoAgendamento.getData(), novoAgendamento.getHora())) {
            throw new RegraDeNegocioException("Este horário já está ocupado");
        }
        List<Produto> produtosReservados = new ArrayList<>();
        for (String idProduto : novoAgendamento.getIdsProdutos()) {
            Produto produto = produtoRepository.findById(idProduto)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada"));
            produto.reservarParaProva();
            produtosReservados.add(produto);
        }
        for (Produto produto : produtosReservados) {
            produtoRepository.save(produto);
        }
        agendamentoRepository.save(novoAgendamento);
        return converterParaResponse(novoAgendamento);
    }
    public void confirmar(String idAgendamento, String idFuncionario) {
        Usuario funcionario = usuarioRepository.buscarPorId(idFuncionario);
        if (funcionario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!funcionario.podeAtenderAgendamentos()) {
            throw new AcessoNegadoException(funcionario.getPerfil() + " não pode confirmar agendamentos");
        }
        Agendamento agendamento = agendamentoRepository.findById(idAgendamento)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento não encontrado"));
        agendamento.confirmar(idFuncionario);
        agendamentoRepository.save(agendamento);
    }
    public void cancelar(String idAgendamento, String idFuncionario) {
        Usuario funcionario = usuarioRepository.buscarPorId(idFuncionario);
        if (funcionario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!funcionario.podeAtenderAgendamentos()) {
            throw new AcessoNegadoException(funcionario.getPerfil() + " não pode cancelar agendamentos");
        }
        Agendamento agendamento = agendamentoRepository.findById(idAgendamento)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento não encontrado"));
        agendamento.cancelar(idFuncionario);

        for (String idProduto : agendamento.getIdsProdutos()) {
            produtoRepository.findById(idProduto).ifPresent(produto -> {
                produto.liberarSeReservada();
                produtoRepository.save(produto);
            });
        }
        agendamentoRepository.save(agendamento);
    }
    public List<AgendamentoResponse> listarTodos(String idFuncionario) {
        Usuario funcionario = usuarioRepository.buscarPorId(idFuncionario);
        if (funcionario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!funcionario.podeAtenderAgendamentos()) {
            throw new AcessoNegadoException(funcionario.getPerfil() + " não pode listar todos os agendamentos");
        }
        List<AgendamentoResponse> listaAgendamentos = new ArrayList<>();
        for (Agendamento agendamento : agendamentoRepository.findAll()) {
            listaAgendamentos.add(converterParaResponse(agendamento));
        }
        return listaAgendamentos;
    }
    public List<AgendamentoResponse> listarDoCliente(String idCliente) {
        Usuario cliente = usuarioRepository.buscarPorId(idCliente);
        if (cliente == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!cliente.podeAgendar()) {
            throw new AcessoNegadoException(cliente.getPerfil() + " não possui agendamentos próprios");
        }
        List<AgendamentoResponse> agendamentosPorCliente = new ArrayList<>();
        for (Agendamento agendamento : agendamentoRepository.findByClienteId(idCliente)) {
            agendamentosPorCliente.add(converterParaResponse(agendamento));
        }
        return agendamentosPorCliente;
    }
    public AgendamentoResponse buscarPorId(String idAgendamento) {
        Agendamento agendamentoEncontrado = agendamentoRepository.findById(idAgendamento)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento não encontrado"));
        return converterParaResponse(agendamentoEncontrado);
    }
    private AgendamentoResponse converterParaResponse(Agendamento agendamento) {
        Usuario clienteAgendamento = usuarioRepository.buscarPorId(agendamento.getIdCliente());
        String nomeCliente = clienteAgendamento != null ? clienteAgendamento.getNome() : "Cliente desconhecido";
        String nomeFuncionario = "Pendente";
        if (agendamento.getIdFuncionario() != null) {
            Usuario funcionarioAtendente = usuarioRepository.buscarPorId(agendamento.getIdFuncionario());
            nomeFuncionario = funcionarioAtendente != null ? funcionarioAtendente.getNome() : "Colaborador";
        }
        List<String> nomesPecasAgendadas = new ArrayList<>();
        for (String idProdutoAgendado : agendamento.getIdsProdutos()) {
            String nomePeca = produtoRepository.findById(idProdutoAgendado)
                    .map(Produto::getNome)
                    .orElse("(Peça removida)");
            nomesPecasAgendadas.add(nomePeca);
        }
        return new AgendamentoResponse(agendamento, nomeCliente, nomeFuncionario, nomesPecasAgendadas);
    }
}