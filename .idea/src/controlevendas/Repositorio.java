package controlevendas;

import java.io.IOException;
import java.util.List;

public interface Repositorio<T> {
    List<T> listar() throws IOException;
    void salvarTodos(List<T> dados) throws IOException;
}
