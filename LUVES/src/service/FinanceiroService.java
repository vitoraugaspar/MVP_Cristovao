package service;

import entity.Locacao;
import entity.Usuario;
import enums.StatusLocacao;
import exception.AcessoNegadoException;
import exception.RecursoNaoEncontradoException;
import exception.RegraDeNegocioException;
import repository.ILocacaoRepository;
import repository.Imp.UsuarioRepository;

import java.util.List;

public class FinanceiroService {
    private final UsuarioRepository usuarioRepository;
    private final ILocacaoRepository locacaoRepository;
    public FinanceiroService(UsuarioRepository usuarioRepository,
                             ILocacaoRepository locacaoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.locacaoRepository = locacaoRepository;
    }
    public void enviarContrato(String idLocacao, String idFuncionario) {
        Usuario usuario = usuarioRepository.buscarPorId(idFuncionario);
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!usuario.podeAtenderAgendamentos()) {
            throw new AcessoNegadoException(usuario.getPerfil() + " não pode enviar contratos ao financeiro");
        }
        Locacao locacao = locacaoRepository.findById(idLocacao)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Locação não encontrada"));
        if (locacao.getStatus() != StatusLocacao.CONFIRMADA) {
            throw new RegraDeNegocioException("Só é possível enviar contrato de locação confirmada");
        }
        locacao.setStatus(StatusLocacao.ENVIADA_FINANCEIRO);
        locacaoRepository.save(locacao);
    }
    public List<Locacao> visualizarContratos(String idFuncionario) {
        Usuario usuario = usuarioRepository.buscarPorId(idFuncionario);
        if (usuario == null) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado");
        }
        if (!usuario.podeVisualizarContratos()) {
            throw new AcessoNegadoException(usuario.getPerfil() + " não pode visualizar contratos");
        }
        return locacaoRepository.findByStatus(StatusLocacao.ENVIADA_FINANCEIRO);
    }
}