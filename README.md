# Controle de Vendas — Java

Projeto de console baseado no requisito "Controle de Vendas" da atividade de Programação Orientada a Objetos (T164).

## Requisitos
- JDK 17 ou superior.
- Não utiliza bibliotecas externas.

## Como executar
No terminal, dentro da pasta `ControleDeVendas`:

```bash
javac -encoding UTF-8 -d out src/controlevendas/*.java
java -cp out controlevendas.Main
```

Os arquivos de dados são criados automaticamente na pasta `dados/`:
- `produtos.csv`
- `clientes.csv`
- `vendas.csv`

Os textos são codificados em Base64 para que caracteres como `;` não quebrem a separação dos campos. Os arquivos são texto simples e permanecem salvos ao fechar o programa.

## Organização
- `Main`: somente inicialização e ligação das camadas; não contém regras de negócio.
- `Aplicacao`: menus, leitura e apresentação dos dados.
- `ControleVendasService`: regras de negócio, validações, vendas e relatórios.
- `Produto`, `Cliente`, `ItemVenda`, `Venda`, `VendaVista`, `VendaPrazo`: classes do domínio.
- `Repositorio` e `Conversor`: interfaces.
- `RepositorioArquivo`: implementação de persistência em arquivos.
- `BancoDados`: configuração dos repositórios.

## Conceitos de POO demonstrados
- **ArrayList:** coleções de produtos, clientes, vendas e itens.
- **Herança:** `VendaVista` e `VendaPrazo` herdam de `Venda`.
- **Polimorfismo:** o sistema calcula o valor recebido chamando `getValorRecebido()` em cada `Venda`; cada subtipo responde de forma diferente.
- **Interfaces:** `Repositorio<T>` e `Conversor<T>` definem contratos implementados/usados pela persistência.
- **Arquivos:** leitura e gravação em arquivos locais com `java.nio.file`.
- **Exceções:** validações lançam `IllegalArgumentException`/`IllegalStateException`; falhas de arquivo usam `IOException`.
- **Encapsulamento e abstração:** atributos privados, métodos de domínio e classe abstrata `Venda`.

## Regras adotadas
- Venda à vista recebe o valor integral no momento da venda.
- Venda a prazo registra cliente e vencimento; como o requisito não define um fluxo de baixa/recebimento posterior, o valor recebido no relatório considera somente vendas à vista.
- O lucro é calculado pela diferença entre o preço unitário efetivamente registrado na venda e o custo unitário do produto, multiplicada pela quantidade.
- Produtos e clientes associados a vendas não podem ser excluídos, preservando o histórico.
- A data é informada no formato `AAAA-MM-DD`.
