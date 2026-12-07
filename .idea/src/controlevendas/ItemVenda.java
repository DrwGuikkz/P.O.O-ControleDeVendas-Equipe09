package controlevendas;

public class ItemVenda {
    private final int codigoProduto;
    private final String descricaoProduto;
    private final int quantidade;
    private final double valorUnitario;
    private final double custoUnitario;

    public ItemVenda(Produto produto, int quantidade) {
        if (produto == null || quantidade <= 0 || quantidade > produto.getEstoque())
            throw new IllegalArgumentException("Produto ou quantidade inválida.");
        this.codigoProduto = produto.getCodigo();
        this.descricaoProduto = produto.getDescricao();
        this.quantidade = quantidade;
        this.valorUnitario = produto.getValorVenda();
        this.custoUnitario = produto.getValorCompra();
    }

    public int getCodigoProduto() { return codigoProduto; }
    public String getDescricaoProduto() { return descricaoProduto; }
    public int getQuantidade() { return quantidade; }
    public double getValorUnitario() { return valorUnitario; }
    public double getCustoUnitario() { return custoUnitario; }
    public double getSubtotal() { return quantidade * valorUnitario; }
    public double getLucro() { return quantidade * (valorUnitario - custoUnitario); }

    public String serializar() {
        return codigoProduto + "," + Codificacao.texto(descricaoProduto) + "," + quantidade + "," + valorUnitario + "," + custoUnitario;
    }
    public static ItemVenda deSerializacao(String s) {
        String[] p = s.split(",", -1);
        return new ItemVenda(Integer.parseInt(p[0]), Codificacao.deTexto(p[1]), Integer.parseInt(p[2]),
                Double.parseDouble(p[3]), Double.parseDouble(p[4]));
    }
    private ItemVenda(int codigo, String descricao, int qtd, double valor, double custo) {
        codigoProduto = codigo; descricaoProduto = descricao; quantidade = qtd; valorUnitario = valor; custoUnitario = custo;
    }
}
