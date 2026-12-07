package controlevendas;

public class Produto {
    private final int codigo;
    private String descricao;
    private double valorCompra;
    private double valorVenda;
    private int estoque;
    private int estoqueMinimo;

    public Produto(int codigo, String descricao, double valorCompra, double valorVenda, int estoque, int estoqueMinimo) {
        if (codigo <= 0 || descricao == null || descricao.isBlank() || valorCompra < 0 ||
            valorVenda < 0 || estoque < 0 || estoqueMinimo < 0) {
            throw new IllegalArgumentException("Dados inválidos para o produto.");
        }
        this.codigo = codigo;
        this.descricao = descricao.trim();
        this.valorCompra = valorCompra;
        this.valorVenda = valorVenda;
        this.estoque = estoque;
        this.estoqueMinimo = estoqueMinimo;
    }

    public int getCodigo() { return codigo; }
    public String getDescricao() { return descricao; }
    public double getValorCompra() { return valorCompra; }
    public double getValorVenda() { return valorVenda; }
    public int getEstoque() { return estoque; }
    public int getEstoqueMinimo() { return estoqueMinimo; }

    public void alterarDados(String descricao, double compra, double venda, int minimo) {
        if (descricao == null || descricao.isBlank() || compra < 0 || venda < 0 || minimo < 0)
            throw new IllegalArgumentException("Informe valores válidos.");
        this.descricao = descricao.trim();
        this.valorCompra = compra;
        this.valorVenda = venda;
        this.estoqueMinimo = minimo;
    }

    public void baixarEstoque(int quantidade) {
        if (quantidade <= 0 || quantidade > estoque)
            throw new IllegalArgumentException("Quantidade inválida ou estoque insuficiente.");
        estoque -= quantidade;
    }

    public String toLinha() {
        return codigo + ";" + Codificacao.texto(descricao) + ";" + valorCompra + ";" +
               valorVenda + ";" + estoque + ";" + estoqueMinimo;
    }

    public static Produto deLinha(String linha) {
        String[] p = linha.split(";", -1);
        return new Produto(Integer.parseInt(p[0]), Codificacao.deTexto(p[1]),
                Double.parseDouble(p[2]), Double.parseDouble(p[3]),
                Integer.parseInt(p[4]), Integer.parseInt(p[5]));
    }

    @Override public String toString() {
        return String.format("Código: %d | %s | Compra: R$ %.2f | Venda: R$ %.2f | Estoque: %d | Mínimo: %d",
                codigo, descricao, valorCompra, valorVenda, estoque, estoqueMinimo);
    }
}
