package controlevendas;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class RepositorioArquivo<T> implements Repositorio<T> {
    private final Path caminho;
    private final Conversor<T> conversor;

    public RepositorioArquivo(Path caminho, Conversor<T> conversor) {
        this.caminho = caminho;
        this.conversor = conversor;
    }

    @Override public List<T> listar() throws IOException {
        List<T> dados = new ArrayList<>();
        if (!Files.exists(caminho)) return dados;
        int numeroLinha = 0;
        for (String linha : Files.readAllLines(caminho, StandardCharsets.UTF_8)) {
            numeroLinha++;
            if (linha.isBlank()) continue;
            try { dados.add(conversor.deLinha(linha)); }
            catch (RuntimeException e) {
                throw new IOException("Registro inválido em " + caminho.getFileName() + ", linha " + numeroLinha, e);
            }
        }
        return dados;
    }

    @Override public void salvarTodos(List<T> dados) throws IOException {
        Files.createDirectories(caminho.getParent());
        List<String> linhas = dados.stream().map(conversor::paraLinha).toList();
        Path temporario = caminho.resolveSibling(caminho.getFileName() + ".tmp");
        Files.write(temporario, linhas, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        try { Files.move(temporario, caminho, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
        catch (AtomicMoveNotSupportedException e) { Files.move(temporario, caminho, StandardCopyOption.REPLACE_EXISTING); }
    }
}
