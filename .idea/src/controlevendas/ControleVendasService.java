package controlevendas;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

public class ControleVendasService {
    private final BancoDados banco;
    private final List<Produto> produtos;
    private final List<Cliente> clientes;
    private final List<Venda> vendas;

    public ControleVendasService(BancoDados banco) throws IOException {
        this.banco = banco;
        produtos = new ArrayList<>(banco.produtos.listar());
        clientes = new ArrayList<>(banco.clientes.listar());
        vendas = new ArrayList<>(banco.vendas.listar());
    }

    public List<Produto> getProdutos() { return List.copyOf(produtos); }
    public List<Cliente> getClientes() { return List.copyOf(clientes); }
    public List<Venda> getVendas() { return List.copyOf(vendas); }

    public Produto buscarProduto(int codigo) {
        return produtos.stream().filter(p -> p.getCodigo() == codigo).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));
    }
    public Cliente buscarCliente(int codigo) {
        return clientes.stream().filter(c -> c.getCodigo() == codigo).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado."));
    }
    private int proximoProduto() { return produtos.stream().mapToInt(Produto::getCodigo).max().orElse(0) + 1; }
    private int proximoCliente() { return clientes.stream().mapToInt(Cliente::getCodigo).max().orElse(0) + 1; }
    private int proximaVenda() { return vendas.stream().mapToInt(Venda::getNumero).max().orElse(0) + 1; }

    public Produto cadastrarProduto(String descricao, double compra, double venda, int estoque, int minimo) throws IOException {
        Produto p = new Produto(proximoProduto(), descricao, compra, venda, estoque, minimo);
        produtos.add(p); banco.produtos.salvarTodos(produtos); return p;
    }
    public void alterarProduto(int codigo, String descricao, double compra, double venda, int minimo) throws IOException {
        buscarProduto(codigo).alterarDados(descricao, compra, venda, minimo);
        banco.produtos.salvarTodos(produtos);
    }
    public void excluirProduto(int codigo) throws IOException {
        if (vendas.stream().flatMap(v -> v.getItens().stream()).anyMatch(i -> i.getCodigoProduto() == codigo))
            throw new IllegalStateException("Produto vinculado a uma venda não pode ser excluído.");
        if (!produtos.removeIf(p -> p.getCodigo() == codigo)) throw new IllegalArgumentException("Produto não encontrado.");
        banco.produtos.salvarTodos(produtos);
    }

    public Cliente cadastrarCliente(String nome, String endereco, String telefone) throws IOException {
        Cliente c = new Cliente(proximoCliente(), nome, endereco, telefone);
        clientes.add(c); banco.clientes.salvarTodos(clientes); return c;
    }
    public void alterarCliente(int codigo, String nome, String endereco, String telefone) throws IOException {
        buscarCliente(codigo).alterarDados(nome, endereco, telefone);
        banco.clientes.salvarTodos(clientes);
    }
    public void excluirCliente(int codigo) throws IOException {
        if (vendas.stream().anyMatch(v -> v.getCodigoCliente() == codigo))
            throw new IllegalStateException("Cliente vinculado a uma venda não pode ser excluído.");
        if (!clientes.removeIf(c -> c.getCodigo() == codigo)) throw new IllegalArgumentException("Cliente não encontrado.");
        banco.clientes.salvarTodos(clientes);
    }

    public Venda realizarVenda(boolean aPrazo, int codigoCliente, LocalDate data, LocalDate vencimento,
                               List<int[]> produtosQuantidades) throws IOException {
        if (produtosQuantidades == null || produtosQuantidades.isEmpty())
            throw new IllegalArgumentException("A venda precisa ter pelo menos um item.");
        if (data == null) throw new IllegalArgumentException("Data inválida.");
        if (aPrazo) buscarCliente(codigoCliente);
        Venda venda = aPrazo ? new VendaPrazo(proximaVenda(), data, codigoCliente, vencimento)
                             : new VendaVista(proximaVenda(), data);

        // Agrupa códigos repetidos e valida o estoque total antes de qualquer baixa.
        Map<Integer, Integer> quantidades = new LinkedHashMap<>();
        for (int[] entrada : produtosQuantidades) {
            if (entrada == null || entrada.length < 2 || entrada[1] <= 0)
                throw new IllegalArgumentException("Item ou quantidade inválida.");
            quantidades.merge(entrada[0], entrada[1], Integer::sum);
        }
        List<ItemVenda> itens = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entrada : quantidades.entrySet()) {
            Produto p = buscarProduto(entrada.getKey());
            itens.add(new ItemVenda(p, entrada.getValue()));
        }
        for (ItemVenda item : itens) buscarProduto(item.getCodigoProduto()).baixarEstoque(item.getQuantidade());
        for (ItemVenda item : itens) venda.adicionarItem(item);
        vendas.add(venda);
        salvarTudo();
        return venda;
    }

    public List<Venda> consultarVendas(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null || fim.isBefore(inicio)) throw new IllegalArgumentException("Período inválido.");
        return vendas.stream().filter(v -> !v.getData().isBefore(inicio) && !v.getData().isAfter(fim)).toList();
    }
    public List<Produto> produtosAbaixoDoMinimo() {
        return produtos.stream().filter(p -> p.getEstoque() < p.getEstoqueMinimo()).toList();
    }
    public int quantidadeVendida(int codigoProduto, LocalDate inicio, LocalDate fim) {
        return consultarVendas(inicio, fim).stream().flatMap(v -> v.getItens().stream())
                .filter(i -> i.getCodigoProduto() == codigoProduto).mapToInt(ItemVenda::getQuantidade).sum();
    }
    public double faturamento(LocalDate inicio, LocalDate fim) {
        return consultarVendas(inicio, fim).stream().mapToDouble(Venda::getTotal).sum();
    }
    public double valorRecebido(LocalDate inicio, LocalDate fim) {
        return consultarVendas(inicio, fim).stream().mapToDouble(Venda::getValorRecebido).sum();
    }
    public double lucro(LocalDate inicio, LocalDate fim) {
        return consultarVendas(inicio, fim).stream().mapToDouble(Venda::getLucro).sum();
    }
    private void salvarTudo() throws IOException {
        banco.produtos.salvarTodos(produtos);
        banco.clientes.salvarTodos(clientes);
        banco.vendas.salvarTodos(vendas);
    }
}
