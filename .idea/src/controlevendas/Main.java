package controlevendas;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        try {
            BancoDados banco = new BancoDados(Path.of("dados"));
            ControleVendasService service = new ControleVendasService(banco);
            Aplicacao aplicacao = new Aplicacao(service);
            aplicacao.iniciar();
        } catch (Exception e) {
            System.err.println("Erro ao iniciar o sistema: " + e.getMessage());
        }
    }
}
