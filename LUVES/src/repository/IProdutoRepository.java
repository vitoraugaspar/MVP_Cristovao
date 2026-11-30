package repository;

import entity.Produto;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IProdutoRepository {
    Produto save(Produto produto);
    List<Produto> findAll();
    Optional<Produto> findById(String id);
    void deleteById(String idProduto);
}
