package controlevendas;

import java.time.LocalDate;

public class VendaPrazo extends Venda {
    private final int codigoCliente;
    private final LocalDate vencimento;

    public VendaPrazo(int numero, LocalDate data, int codigoCliente, LocalDate vencimento) {
        super(numero, data);
        if (codigoCliente <= 0 || vencimento == null || vencimento.isBefore(data))
            throw new IllegalArgumentException("Cliente inválido ou vencimento anterior à venda.");
        this.codigoCliente = codigoCliente;
        this.vencimento = vencimento;
    }
    @Override public String getTipo() { return "PRAZO"; }
    @Override public int getCodigoCliente() { return codigoCliente; }
    @Override public LocalDate getVencimento() { return vencimento; }
    @Override public double getValorRecebido() { return 0.0; }
}
