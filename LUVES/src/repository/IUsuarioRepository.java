package repository;

import entity.Usuario;

public interface IUsuarioRepository {
    void cadastrar(Usuario usuario);
    Usuario buscarPorId(String idProcurado);
    Usuario buscarPorNome(String nomeProcurado);
    boolean excluirFuncionario(String nomeProcurado);
}