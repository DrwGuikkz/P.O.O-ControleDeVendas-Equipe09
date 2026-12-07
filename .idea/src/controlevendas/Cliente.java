package controlevendas;

public class Cliente {
    private final int codigo;
    private String nome;
    private String endereco;
    private String telefone;

    public Cliente(int codigo, String nome, String endereco, String telefone) {
        if (codigo <= 0 || vazio(nome) || vazio(endereco) || vazio(telefone))
            throw new IllegalArgumentException("Dados inválidos para o cliente.");
        this.codigo = codigo;
        this.nome = nome.trim();
        this.endereco = endereco.trim();
        this.telefone = telefone.trim();
    }

    private static boolean vazio(String s) { return s == null || s.isBlank(); }
    public int getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public String getEndereco() { return endereco; }
    public String getTelefone() { return telefone; }

    public void alterarDados(String nome, String endereco, String telefone) {
        if (vazio(nome) || vazio(endereco) || vazio(telefone))
            throw new IllegalArgumentException("Preencha todos os dados do cliente.");
        this.nome = nome.trim();
        this.endereco = endereco.trim();
        this.telefone = telefone.trim();
    }

    public String toLinha() {
        return codigo + ";" + Codificacao.texto(nome) + ";" + Codificacao.texto(endereco) + ";" + Codificacao.texto(telefone);
    }

    public static Cliente deLinha(String linha) {
        String[] p = linha.split(";", -1);
        return new Cliente(Integer.parseInt(p[0]), Codificacao.deTexto(p[1]),
                Codificacao.deTexto(p[2]), Codificacao.deTexto(p[3]));
    }

    @Override public String toString() {
        return String.format("Código: %d | %s | Endereço: %s | Telefone: %s", codigo, nome, endereco, telefone);
    }
}
