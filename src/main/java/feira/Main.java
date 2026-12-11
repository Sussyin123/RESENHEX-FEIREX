package feira;

import feira.dao.ProdutoDAO;
import feira.dao.ProdutoDAOImpl;
import feira.model.Produto;
import feira.util.Conexao;

import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final ProdutoDAO dao = new ProdutoDAOImpl();

    public static void main(String[] args) {
        Conexao.criarTabela();

        int opcao;
        do {
            System.out.println("\n===== ESTOQUE - FEIRA DA PRATA =====");
            System.out.println("1 - Cadastrar produto");
            System.out.println("2 - Listar produtos");
            System.out.println("3 - Entrada de estoque");
            System.out.println("4 - Vender produto");
            System.out.println("5 - Ver estoque baixo");
            System.out.println("6 - Remover produto");
            System.out.println("0 - Sair");
            System.out.print("Escolha: ");

            try {
                opcao = Integer.parseInt(sc.nextLine());
                executar(opcao);
            } catch (NumberFormatException e) {
                System.out.println("Digite apenas números!");
                opcao = -1;
            } catch (IllegalArgumentException e) {
                System.out.println("Erro: " + e.getMessage());
                opcao = -1;
            }
        } while (opcao != 0);

        System.out.println("Até logo!");
    }

    private static void executar(int opcao) {
        switch (opcao) {
            case 1 -> cadastrar();
            case 2 -> listar(dao.listarTodos());
            case 3 -> entrada();
            case 4 -> vender();
            case 5 -> estoqueBaixo();
            case 6 -> remover();
            case 0 -> { }
            default -> System.out.println("Opção inválida.");
        }
    }

    private static void cadastrar() {
        System.out.print("Nome do produto: ");
        String nome = sc.nextLine();
        System.out.print("Preço (R$): ");
        double preco = Double.parseDouble(sc.nextLine().replace(',', '.'));
        System.out.print("Quantidade: ");
        int qtd = Integer.parseInt(sc.nextLine());
        System.out.print("Estoque mínimo (para o alerta): ");
        int min = Integer.parseInt(sc.nextLine());

        dao.inserir(new Produto(0, nome, preco, qtd, min));
        System.out.println("Produto cadastrado!");
    }

    private static void entrada() {
        Produto p = buscar();
        if (p == null) return;
        System.out.print("Quantidade que chegou: ");
        p.adicionarEstoque(Integer.parseInt(sc.nextLine()));
        dao.atualizar(p);
        System.out.println("Estoque atualizado!");
    }

    private static void vender() {
        Produto p = buscar();
        if (p == null) return;
        System.out.print("Quantidade vendida: ");
        int qtd = Integer.parseInt(sc.nextLine());
        p.vender(qtd);
        dao.atualizar(p);
        System.out.printf("Venda registrada! Total: R$ %.2f%n", qtd * p.getPreco());
        if (p.isEstoqueBaixo()) {
            System.out.println("Atenção: estoque baixo de " + p.getNome() + "!");
        }
    }

    private static void estoqueBaixo() {
        System.out.println("--- Produtos com estoque baixo ---");
        boolean achou = false;
        for (Produto p : dao.listarTodos()) {
            if (p.isEstoqueBaixo()) {
                System.out.println(p);
                achou = true;
            }
        }
        if (!achou) System.out.println("Nenhum produto com estoque baixo.");
    }

    private static void remover() {
        System.out.print("ID do produto: ");
        dao.remover(Integer.parseInt(sc.nextLine()));
        System.out.println("Produto removido (se existia).");
    }

    private static Produto buscar() {
        System.out.print("ID do produto: ");
        Produto p = dao.buscarPorId(Integer.parseInt(sc.nextLine()));
        if (p == null) System.out.println("Produto não encontrado.");
        return p;
    }

    private static void listar(List<Produto> lista) {
        if (lista.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
            return;
        }
        for (Produto p : lista) {
            System.out.println(p);
        }
    }
}
