package controlevendas;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class BancoDados {
    public final Repositorio<Produto> produtos;
    public final Repositorio<Cliente> clientes;
    public final Repositorio<Venda> vendas;

    public BancoDados(Path pasta) {
        produtos = new RepositorioArquivo<>(pasta.resolve("produtos.csv"),
                new Conversor<>() {
                    public String paraLinha(Produto p) { return p.toLinha(); }
                    public Produto deLinha(String s) { return Produto.deLinha(s); }
                });
        clientes = new RepositorioArquivo<>(pasta.resolve("clientes.csv"),
                new Conversor<>() {
                    public String paraLinha(Cliente c) { return c.toLinha(); }
                    public Cliente deLinha(String s) { return Cliente.deLinha(s); }
                });
        vendas = new RepositorioArquivo<>(pasta.resolve("vendas.csv"),
                new Conversor<>() {
                    public String paraLinha(Venda v) { return v.toLinha(); }
                    public Venda deLinha(String s) { return Venda.deLinha(s); }
                });
    }
}
