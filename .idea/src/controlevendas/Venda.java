package controlevendas;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public abstract class Venda {
    private final int numero;
    private final LocalDate data;
    private final List<ItemVenda> itens = new ArrayList<>();

    protected Venda(int numero, LocalDate data) {
        if (numero <= 0 || data == null) throw new IllegalArgumentException("Venda inválida.");
        this.numero = numero;
        this.data = data;
    }

    public int getNumero() { return numero; }
    public LocalDate getData() { return data; }
    public List<ItemVenda> getItens() { return List.copyOf(itens); }
    public void adicionarItem(ItemVenda item) { itens.add(item); }
    public double getTotal() { return itens.stream().mapToDouble(ItemVenda::getSubtotal).sum(); }
    public double getLucro() { return itens.stream().mapToDouble(ItemVenda::getLucro).sum(); }
    public abstract String getTipo();
    public abstract int getCodigoCliente();
    public abstract LocalDate getVencimento();
    public abstract double getValorRecebido();

    public String toLinha() {
        StringBuilder itensTexto = new StringBuilder();
        for (ItemVenda item : itens) {
            if (!itensTexto.isEmpty()) itensTexto.append("~");
            itensTexto.append(item.serializar());
        }
        return numero + ";" + data + ";" + getTipo() + ";" + getCodigoCliente() + ";" +
                (getVencimento() == null ? "-" : getVencimento()) + ";" +
                Codificacao.texto(itensTexto.toString());
    }

    public static Venda deLinha(String linha) {
        String[] p = linha.split(";", -1);
        LocalDate data = LocalDate.parse(p[1]);
        Venda venda;
        if (p[2].equals("VISTA")) venda = new VendaVista(Integer.parseInt(p[0]), data);
        else venda = new VendaPrazo(Integer.parseInt(p[0]), data, Integer.parseInt(p[3]), LocalDate.parse(p[4]));
        String itensTexto = Codificacao.deTexto(p[5]);
        if (!itensTexto.isBlank()) for (String item : itensTexto.split("~")) venda.adicionarItem(ItemVenda.deSerializacao(item));
        return venda;
    }
}
