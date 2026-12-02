package service;

import dto.LocacaoRequest;
import dto.LocacaoResponse;
import entity.Locacao;
import entity.Produto;
import entity.Usuario;
import exception.AcessoNegadoException;
import exception.RecursoNaoEncontradoException;
import exception.RegraDeNegocioException;
import repository.ILocacaoRepository;
import repository.IProdutoRepository;
import repository.IUsuarioRepository;
import java.util.ArrayList;
import java.util.List;

public class LocacaoService {
    private final ILocacaoRepository locacaoRepository;
    private final IProdutoRepository produtoRepository;
    private final IUsuarioRepository usuarioRepository;

    public LocacaoService(ILocacaoRepository locacaoRepository,
                          IProdutoRepository produtoRepository,
                          IUsuarioRepository usuarioRepository) {
        this.locacaoRepository = locacaoRepository;
        this.produtoRepository = produtoRepository;
        this.usuarioRepository = usuarioRepository;
    }
    public LocacaoResponse solicitarLocacao(LocacaoRequest locacaoRequest) {
        Usuario cliente = usuarioRepository.buscarPorId(locacaoRequest.getIdCliente());
        if (cliente == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!cliente.podeAgendar()) {
            throw new AcessoNegadoException(cliente.getPerfil() + " não pode solicitar locações");
        }
        Produto produtoSolicitado = produtoRepository.findById(locacaoRequest.getIdProduto())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada"));
        if (!produtoSolicitado.isDisponivel()) {
            throw new RegraDeNegocioException("A peça não está disponível para locação");
        }
        if (locacaoRepository.existsAtivaByProdutoId(locacaoRequest.getIdProduto())) {
            throw new RegraDeNegocioException("Já existe uma locação ativa para esta peça");
        }
        Locacao novaLocacao = new Locacao(
                locacaoRequest.getIdProduto(),
                locacaoRequest.getIdCliente(),
                produtoSolicitado.getPreco(),
                locacaoRequest.getDataEnvio(),
                locacaoRequest.getDataDevolucao()
        );
        locacaoRepository.save(novaLocacao);
        return converterParaResponse(novaLocacao);
    }
    public void confirmar(String idLocacao, String idFuncionario) {
        Usuario funcionario = usuarioRepository.buscarPorId(idFuncionario);
        if (funcionario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!funcionario.podeAtenderAgendamentos()) {
            throw new AcessoNegadoException(funcionario.getPerfil() + " não pode confirmar locações");
        }
        Locacao locacao = locacaoRepository.findById(idLocacao)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Locação não encontrada"));
        Produto produtoLocacao = produtoRepository.findById(locacao.getIdProduto())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada"));
        produtoLocacao.alugar();
        locacao.confirmar(idFuncionario);
        produtoRepository.save(produtoLocacao);
        locacaoRepository.save(locacao);
    }
    public void cancelar(String idLocacao, String idFuncionario) {
        Usuario funcionario = usuarioRepository.buscarPorId(idFuncionario);
        if (funcionario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!funcionario.podeAtenderAgendamentos()) {
            throw new AcessoNegadoException(funcionario.getPerfil() + " não pode cancelar locações");
        }
        Locacao locacao = locacaoRepository.findById(idLocacao)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Locação não encontrada"));
        boolean estavaConfirmada = locacao.cancelar(idFuncionario);
        if (estavaConfirmada) {
            produtoRepository.findById(locacao.getIdProduto()).ifPresent(produto -> {
                produto.devolverSeAlugada();
                produtoRepository.save(produto);
            });
        }
        locacaoRepository.save(locacao);
    }
    public List<LocacaoResponse> listarTodas(String idFuncionario) {
        Usuario funcionario = usuarioRepository.buscarPorId(idFuncionario);
        if (funcionario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!funcionario.podeAtenderAgendamentos()) {
            throw new AcessoNegadoException(funcionario.getPerfil() + " não pode listar locações");
        }
        List<LocacaoResponse> todasLocacoes = new ArrayList<>();
        for (Locacao locacao : locacaoRepository.findAll()) {
            todasLocacoes.add(converterParaResponse(locacao));
        }
        return todasLocacoes;
    }
    public List<LocacaoResponse> listarDoCliente(String idCliente) {
        Usuario cliente = usuarioRepository.buscarPorId(idCliente);
        if (cliente == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!cliente.podeAgendar()) {
            throw new AcessoNegadoException(cliente.getPerfil() + " não possui locações próprias");
        }
        List<LocacaoResponse> locacoesPorCliente = new ArrayList<>();
        for (Locacao locacao : locacaoRepository.findByClienteId(idCliente)) {
            locacoesPorCliente.add(converterParaResponse(locacao));
        }
        return locacoesPorCliente;
    }
    public LocacaoResponse converterParaResponse(Locacao locacao) {
        String nomePeca = produtoRepository.findById(locacao.getIdProduto())
                .map(Produto::getNome)
                .orElse("(Peça removida)");

        Usuario clienteLocacao = usuarioRepository.buscarPorId(locacao.getIdCliente());
        String nomeCliente = clienteLocacao != null ? clienteLocacao.getNome() : "Cliente desconhecido";

        String nomeVendedor = "Pendente";
        if (locacao.getIdVendedor() != null) {
            Usuario vendedorLocacao = usuarioRepository.buscarPorId(locacao.getIdVendedor());
            nomeVendedor = vendedorLocacao != null ? vendedorLocacao.getNome() : "Colaborador";
        }
        return new LocacaoResponse(locacao, nomePeca, nomeCliente, nomeVendedor);
    }
}