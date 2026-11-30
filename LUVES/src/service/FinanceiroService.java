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
import java.util.UUID;

public class FinanceiroService {
        private final UsuarioRepository usuarioRepository;
        private final ILocacaoRepository locacaoRepository;
        public FinanceiroService(UsuarioRepository usuarioRepository,
                                 ILocacaoRepository locacaoRepository) {
            this.usuarioRepository = usuarioRepository;
            this.locacaoRepository = locacaoRepository;
        }
        public void enviarContrato(String idLocacao, String idFuncionario) {
           entity.Usuario usuario = usuarioRepository.buscarPorId(String.valueOf(idFuncionario));
            if (usuario == null) {
                throw new RecursoNaoEncontradoException("Funcionário não encontrado");
            }
            if (usuario.getCargo().equals("cliente")) {
                throw new AcessoNegadoException("Apenas funcionários podem enviar contratos ao financeiro");
            }
            Locacao locacao = locacaoRepository.findById(idLocacao)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento não encontrado"));
            if (locacao.getStatus() != StatusLocacao.CONFIRMADA) {
                throw new RegraDeNegocioException("Só é possível enviar contrato de agendamento confirmado");
            }
            locacao.setStatus(StatusLocacao.ENVIADA_FINANCEIRO);
            locacaoRepository.save(locacao);
        }
        public List<Locacao> visualizarContratos(String idFuncionario) {
            Usuario usuario = usuarioRepository.buscarPorId(String.valueOf(idFuncionario));
            if (usuario == null) {
                throw new RecursoNaoEncontradoException("Funcionário não encontrado");
            }
            if (usuario.getCargo().equals("cliente") || usuario.getCargo().equals("funcionario")) {
                throw new AcessoNegadoException("Apenas o proprietário pode visualizar contratos");
            }
            return locacaoRepository.findByStatus(StatusLocacao.ENVIADA_FINANCEIRO);
        }
}

