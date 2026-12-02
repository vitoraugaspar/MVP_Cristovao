package service;

import dto.LocacaoResponse;
import entity.Locacao;
import entity.Produto;
import entity.Usuario;
import enums.StatusLocacao;
import exception.AcessoNegadoException;
import exception.RecursoNaoEncontradoException;
import repository.ILocacaoRepository;
import repository.IProdutoRepository;
import repository.IUsuarioRepository;

import java.util.ArrayList;
import java.util.List;

public class FinanceiroService {
    private final IUsuarioRepository usuarioRepository;
    private final ILocacaoRepository locacaoRepository;
    private final IProdutoRepository produtoRepository;

    public FinanceiroService(IUsuarioRepository usuarioRepository,
                             ILocacaoRepository locacaoRepository,
                             IProdutoRepository produtoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.locacaoRepository = locacaoRepository;
        this.produtoRepository = produtoRepository;
    }
    public void enviarContrato(String idLocacao, String idFuncionario) {
        Usuario funcionario = usuarioRepository.buscarPorId(idFuncionario);
        if (funcionario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!funcionario.podeAtenderAgendamentos()) {
            throw new AcessoNegadoException(funcionario.getPerfil() + " não pode enviar contratos ao financeiro");
        }
        Locacao locacao = locacaoRepository.findById(idLocacao)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Locação não encontrada"));
        locacao.enviarParaFinanceiro();
        locacaoRepository.save(locacao);
    }
    public List<LocacaoResponse> visualizarContratos(String idFuncionario) {
        Usuario usuario = usuarioRepository.buscarPorId(idFuncionario);
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!usuario.podeVisualizarContratos()) {
            throw new AcessoNegadoException(usuario.getPerfil() + " não pode visualizar contratos");
        }
        List<LocacaoResponse> contratosEnviados = new ArrayList<>();
        for (Locacao locacao : locacaoRepository.findByStatus(StatusLocacao.ENVIADA_FINANCEIRO)) {
            String nomePeca = produtoRepository.findById(locacao.getIdProduto())
                    .map(Produto::getNome)
                    .orElse("(Peça removida)");
            Usuario clienteLocacao = usuarioRepository.buscarPorId(locacao.getIdCliente());
            String nomeCliente = clienteLocacao != null ? clienteLocacao.getNome() : "Cliente desconhecido";
            Usuario vendedorLocacao = locacao.getIdVendedor() != null ? usuarioRepository.buscarPorId(locacao.getIdVendedor()) : null;
            String nomeVendedor = vendedorLocacao != null ? vendedorLocacao.getNome() : "Colaborador";
            contratosEnviados.add(new LocacaoResponse(locacao, nomePeca, nomeCliente, nomeVendedor));
        }
        return contratosEnviados;
    }
}