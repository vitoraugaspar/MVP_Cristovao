package service;

import dto.UsuarioRequest;
import dto.UsuarioResponse;
import entity.Usuario;
import enums.Cargo;
import exception.AcessoNegadoException;
import exception.RegraDeNegocioException;
import repository.IUsuarioRepository;
import utils.GeradorID;

public class ContaService {
    private final IUsuarioRepository usuarioRepository;

    public ContaService(IUsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }
    public UsuarioResponse cadastrarClienteOuProprietario(UsuarioRequest usuarioRequest) {
        if (usuarioRequest == null || usuarioRequest.getNome() == null) {
            throw new RegraDeNegocioException("Dados do usuário são obrigatórios.");
        }
        String nomeLimpo = usuarioRequest.getNome().trim();
        if (usuarioRepository.buscarPorNome(nomeLimpo) != null) {
            throw new RegraDeNegocioException("Usuário já existe!");
        }
        Cargo cargoDefinido = nomeLimpo.equalsIgnoreCase("Mariana Marques")
                ? Cargo.PROPRIETARIO
                : Cargo.CLIENTE;

        Usuario novoUsuario = Usuario.criarPorCargo(GeradorID.gerarID(), nomeLimpo, usuarioRequest.getSenha(), cargoDefinido);
        usuarioRepository.cadastrar(novoUsuario);
        return new UsuarioResponse(novoUsuario);
    }
    public UsuarioResponse cadastrarColaborador(UsuarioRequest colaboradorRequest, String idProprietario) {
        Usuario proprietario = usuarioRepository.buscarPorId(idProprietario);
        if (proprietario == null || !proprietario.podeGerenciarFuncionarios()) {
            throw new AcessoNegadoException("Apenas o proprietário pode cadastrar colaboradores.");
        }
        if (colaboradorRequest == null || colaboradorRequest.getNome() == null) {
            throw new RegraDeNegocioException("Dados do colaborador são obrigatórios.");
        }
        String nomeLimpo = colaboradorRequest.getNome().trim();
        if (usuarioRepository.buscarPorNome(nomeLimpo) != null) {
            throw new RegraDeNegocioException("Usuário já existe!");
        }
        Usuario novoColaborador = Usuario.criarPorCargo(GeradorID.gerarID(), nomeLimpo, colaboradorRequest.getSenha(), Cargo.COLABORADOR);
        usuarioRepository.cadastrar(novoColaborador);
        return new UsuarioResponse(novoColaborador);
    }
    public void excluirColaborador(String nomeColaborador, String idProprietario) {
        Usuario proprietario = usuarioRepository.buscarPorId(idProprietario);
        if (proprietario == null || !proprietario.podeGerenciarFuncionarios()) {
            throw new AcessoNegadoException("Apenas o proprietário pode excluir colaboradores.");
        }
        if (!usuarioRepository.excluirFuncionario(nomeColaborador)) {
            throw new RegraDeNegocioException("Colaborador não encontrado.");
        }
    }
    public UsuarioResponse login(UsuarioRequest loginRequest) {
        if (loginRequest == null || loginRequest.getNome() == null) {
            throw new RegraDeNegocioException("Usuário ou senha incorretos.");
        }
        Usuario usuarioEncontrado = usuarioRepository.buscarPorNome(loginRequest.getNome().trim());
        if (usuarioEncontrado == null || !usuarioEncontrado.senhaConfere(loginRequest.getSenha())) {
            throw new RegraDeNegocioException("Usuário ou senha incorretos.");
        }
        return new UsuarioResponse(usuarioEncontrado);
    }
}