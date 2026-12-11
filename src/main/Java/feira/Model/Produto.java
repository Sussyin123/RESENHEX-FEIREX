package feira.model;

public class Produto {

    private int id;
    private String nome;
    private double preco;
    private int quantidade;
    private int estoqueMinimo;

    public Produto(int id, String nome, double preco, int quantidade, int estoqueMinimo) {
        this.id = id;
        this.nome = nome;
        this.preco = preco;
        this.quantidade = quantidade;
        this.estoqueMinimo = estoqueMinimo;
    }

    public void vender(int qtd) {
        if (qtd <= 0) {
            throw new IllegalArgumentException("Quantidade inválida.");
        }
        if (qtd > quantidade) {
            throw new IllegalArgumentException("Estoque insuficiente! Disponível: " + quantidade);
        }
        quantidade -= qtd;
    }

    public void adicionarEstoque(int qtd) {
        if (qtd <= 0) {
            throw new IllegalArgumentException("Quantidade inválida.");
        }
        quantidade += qtd;
    }

    public boolean isEstoqueBaixo() {
        return quantidade <= estoqueMinimo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public double getPreco() { return preco; }
    public void setPreco(double preco) { this.preco = preco; }

    public int getQuantidade() { return quantidade; }
    public int getEstoqueMinimo() { return estoqueMinimo; }

    @Override
    public String toString() {
        String alerta = isEstoqueBaixo() ? "  <-- ESTOQUE BAIXO!" : "";
        return String.format("[%d] %s | R$ %.2f | Qtd: %d | Mínimo: %d%s",
                id, nome, preco, quantidade, estoqueMinimo, alerta);
    }
}
