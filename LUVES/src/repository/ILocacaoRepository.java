package repository;

import entity.Locacao;
import enums.StatusLocacao;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ILocacaoRepository {
    boolean existsAtivaByProdutoId(String idProduto);
    Optional<Locacao> findById(String idLocacao);
    void save(Locacao locacao);
    List<Locacao> findAll();
    List<Locacao> findByClienteId(String idCliente);
    List<Locacao> findByStatus(StatusLocacao statusLocacao);
}
