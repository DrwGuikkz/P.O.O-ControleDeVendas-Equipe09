package controlevendas;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Aplicacao {
    private final ControleVendasService service;
    private final Scanner entrada = new Scanner(System.in);

    public Aplicacao(ControleVendasService service) { this.service = service; }

    public void iniciar() {
        boolean executando = true;
        while (executando) {
            System.out.println("\n===== CONTROLE DE VENDAS =====");
            System.out.println("1 - Manutenção de produtos");
            System.out.println("2 - Manutenção de clientes");
            System.out.println("3 - Realizar venda");
            System.out.println("4 - Consultas e relatórios");
            System.out.println("0 - Encerrar");
            int opcao = lerInt("Opção: ");
            try {
                switch (opcao) {
                    case 1 -> menuProdutos();
                    case 2 -> menuClientes();
                    case 3 -> realizarVenda();
                    case 4 -> menuConsultas();
                    case 0 -> executando = false;
                    default -> System.out.println("Opção inválida.");
                }
            } catch (IOException | IllegalArgumentException | IllegalStateException e) {
                System.out.println("Não foi possível concluir: " + e.getMessage());
            }
        }
        System.out.println("Sistema encerrado.");
    }

    private void menuProdutos() throws IOException {
        System.out.println("\n--- PRODUTOS ---\n1-Cadastrar  2-Consultar  3-Alterar  4-Excluir  5-Listar  0-Voltar");
        switch (lerInt("Opção: ")) {
            case 1 -> {
                Produto p = service.cadastrarProduto(lerTexto("Descrição: "), lerDouble("Valor de compra: "),
                        lerDouble("Valor de venda: "), lerInt("Estoque inicial: "), lerInt("Estoque mínimo: "));
                System.out.println("Cadastrado: " + p);
            }
            case 2 -> System.out.println(service.buscarProduto(lerInt("Código: ")));
            case 3 -> {
                int cod = lerInt("Código: ");
                service.alterarProduto(cod, lerTexto("Nova descrição: "), lerDouble("Novo valor de compra: "),
                        lerDouble("Novo valor de venda: "), lerInt("Novo estoque mínimo: "));
                System.out.println("Produto alterado.");
            }
            case 4 -> { service.excluirProduto(lerInt("Código: ")); System.out.println("Produto excluído."); }
            case 5 -> listar(service.getProdutos());
            case 0 -> { }
            default -> System.out.println("Opção inválida.");
        }
    }

    private void menuClientes() throws IOException {
        System.out.println("\n--- CLIENTES ---\n1-Cadastrar  2-Consultar  3-Alterar  4-Excluir  5-Listar  0-Voltar");
        switch (lerInt("Opção: ")) {
            case 1 -> System.out.println("Cadastrado: " + service.cadastrarCliente(
                    lerTexto("Nome: "), lerTexto("Endereço: "), lerTexto("Telefone: ")));
            case 2 -> System.out.println(service.buscarCliente(lerInt("Código: ")));
            case 3 -> {
                int cod = lerInt("Código: ");
                service.alterarCliente(cod, lerTexto("Novo nome: "), lerTexto("Novo endereço: "), lerTexto("Novo telefone: "));
                System.out.println("Cliente alterado.");
            }
            case 4 -> { service.excluirCliente(lerInt("Código: ")); System.out.println("Cliente excluído."); }
            case 5 -> listar(service.getClientes());
            case 0 -> { }
            default -> System.out.println("Opção inválida.");
        }
    }

    private void realizarVenda() throws IOException {
        LocalDate data = lerData("Data da venda (AAAA-MM-DD): ");
        int tipo = lerInt("Tipo: 1-À vista  2-A prazo: ");
        boolean prazo = tipo == 2;
        if (tipo != 1 && tipo != 2) throw new IllegalArgumentException("Tipo de venda inválido.");
        int cliente = prazo ? lerInt("Código do cliente: ") : -1;
        LocalDate vencimento = prazo ? lerData("Data de vencimento (AAAA-MM-DD): ") : null;
        List<int[]> itens = new ArrayList<>();
        boolean mais = true;
        while (mais) {
            listar(service.getProdutos());
            int codigo = lerInt("Código do produto: ");
            int quantidade = lerInt("Quantidade: ");
            itens.add(new int[]{codigo, quantidade});
            mais = lerTexto("Adicionar outro produto? (s/n): ").equalsIgnoreCase("s");
        }
        Venda venda = service.realizarVenda(prazo, cliente, data, vencimento, itens);
        System.out.printf("Venda %d registrada. Total: R$ %.2f%n", venda.getNumero(), venda.getTotal());
    }

    private void menuConsultas() {
        System.out.println("\n--- CONSULTAS ---\n1-Vendas por período  2-Produtos abaixo do mínimo  3-Quantidade vendida por produto  0-Voltar");
        switch (lerInt("Opção: ")) {
            case 1 -> {
                LocalDate inicio = lerData("Data inicial (AAAA-MM-DD): ");
                LocalDate fim = lerData("Data final (AAAA-MM-DD): ");
                List<Venda> vendas = service.consultarVendas(inicio, fim);
                listar(vendas);
                System.out.printf("Quantidade de vendas: %d%nFaturamento: R$ %.2f%nValor recebido: R$ %.2f%nLucro: R$ %.2f%n",
                        vendas.size(), service.faturamento(inicio, fim), service.valorRecebido(inicio, fim), service.lucro(inicio, fim));
            }
            case 2 -> listar(service.produtosAbaixoDoMinimo());
            case 3 -> {
                int codigo = lerInt("Código do produto: ");
                LocalDate inicio = lerData("Data inicial (AAAA-MM-DD): ");
                LocalDate fim = lerData("Data final (AAAA-MM-DD): ");
                System.out.println("Quantidade vendida: " + service.quantidadeVendida(codigo, inicio, fim));
            }
            case 0 -> { }
            default -> System.out.println("Opção inválida.");
        }
    }

    private int lerInt(String mensagem) {
        try { System.out.print(mensagem); return Integer.parseInt(entrada.nextLine().trim()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Digite um número inteiro válido."); }
    }
    private double lerDouble(String mensagem) {
        try { System.out.print(mensagem); return Double.parseDouble(entrada.nextLine().trim().replace(",", ".")); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Digite um valor numérico válido."); }
    }
    private String lerTexto(String mensagem) { System.out.print(mensagem); return entrada.nextLine().trim(); }
    private LocalDate lerData(String mensagem) {
        try { return LocalDate.parse(lerTexto(mensagem)); }
        catch (DateTimeParseException e) { throw new IllegalArgumentException("Data inválida. Use AAAA-MM-DD."); }
    }
    private void listar(List<?> dados) {
        if (dados.isEmpty()) System.out.println("Nenhum registro encontrado.");
        else dados.forEach(System.out::println);
    }
}
