package feira.dao;

import feira.model.Produto;
import java.util.List;

public interface ProdutoDAO {
    void inserir(Produto produto);
    void atualizar(Produto produto);
    void remover(int id);
    Produto buscarPorId(int id);
    List<Produto> listarTodos();
}
