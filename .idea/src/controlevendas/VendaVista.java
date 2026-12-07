package controlevendas;

import java.time.LocalDate;

public class VendaVista extends Venda {
    public VendaVista(int numero, LocalDate data) { super(numero, data); }
    @Override public String getTipo() { return "VISTA"; }
    @Override public int getCodigoCliente() { return -1; }
    @Override public LocalDate getVencimento() { return null; }
    @Override public double getValorRecebido() { return getTotal(); }
}
