package feira.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import feira.dao.ProdutoDAO;
import feira.dao.ProdutoDAOImpl;
import feira.model.Produto;
import feira.util.Conexao;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Interface web do Resenhex Feirex.
 * Usa o mesmo ProdutoDAO e o mesmo banco (feira.db) da versão de terminal.
 * Não precisa de nenhuma dependência extra: usa o servidor HTTP que já vem no JDK.
 */
public class Servidor {

    private static final ProdutoDAO dao = new ProdutoDAOImpl();

    // Só estes arquivos são servidos (evita acessar outras pastas do computador)
    private static final Map<String, String> ARQUIVOS = Map.of(
            "index.html", "text/html; charset=utf-8",
            "style.css", "text/css; charset=utf-8",
            "app.js", "application/javascript; charset=utf-8");

    public static void main(String[] args) throws IOException {
        int porta = args.length > 0 ? Integer.parseInt(args[0]) : 8080;

        Conexao.criarTabela();

        // "127.0.0.1" = só acessível neste computador
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", porta), 0);
        server.createContext("/api/produtos", Servidor::api);
        server.createContext("/", Servidor::estatico);
        server.start();

        System.out.println("Resenhex Feirex rodando em http://localhost:" + porta);
        System.out.println("Pressione Ctrl+C para parar.");
    }

    // ---------------------------------------------------------------- API

    private static void api(HttpExchange ex) throws IOException {
        try {
            String metodo = ex.getRequestMethod();
            // /api/produtos[/{id}[/{acao}]]  ->  ["", "api", "produtos", id, acao]
            String[] partes = ex.getRequestURI().getPath().split("/");

            if (partes.length == 3) {
                if (metodo.equals("GET")) {
                    responder(ex, 200, listaJson(dao.listarTodos()));
                } else if (metodo.equals("POST")) {
                    criar(ex);
                } else {
                    responder(ex, 405, erro("Método não permitido."));
                }
                return;
            }

            int id = Integer.parseInt(partes[3]);

            if (partes.length == 4 && metodo.equals("DELETE")) {
                dao.remover(id);
                responder(ex, 200, "{\"ok\":true}");
            } else if (partes.length == 5 && metodo.equals("POST")) {
                movimentar(ex, id, partes[4]);
            } else {
                responder(ex, 404, erro("Rota não encontrada."));
            }

        } catch (IllegalArgumentException e) { // inclui NumberFormatException
            responder(ex, 400, erro(e.getMessage()));
        } catch (Exception e) {
            responder(ex, 500, erro("Erro interno: " + e.getMessage()));
        }
    }

    private static void criar(HttpExchange ex) throws IOException {
        String corpo = lerCorpo(ex);
        String nome = texto(corpo, "nome").trim();
        double preco = numero(corpo, "preco");
        int quantidade = (int) numero(corpo, "quantidade");
        int minimo = (int) numero(corpo, "estoqueMinimo");

        if (nome.isEmpty()) throw new IllegalArgumentException("Informe o nome do produto.");
        if (preco < 0) throw new IllegalArgumentException("Preço não pode ser negativo.");
        if (quantidade < 0) throw new IllegalArgumentException("Quantidade não pode ser negativa.");
        if (minimo < 0) throw new IllegalArgumentException("Estoque mínimo não pode ser negativo.");

        dao.inserir(new Produto(0, nome, preco, quantidade, minimo));
        responder(ex, 201, "{\"ok\":true}");
    }

    private static void movimentar(HttpExchange ex, int id, String acao) throws IOException {
        Produto p = dao.buscarPorId(id);
        if (p == null) {
            responder(ex, 404, erro("Produto não encontrado."));
            return;
        }

        int qtd = (int) numero(lerCorpo(ex), "quantidade");

        switch (acao) {
            case "entrada" -> p.adicionarEstoque(qtd);
            case "venda" -> p.vender(qtd);
            default -> {
                responder(ex, 404, erro("Ação desconhecida."));
                return;
            }
        }

        dao.atualizar(p);
        responder(ex, 200, produtoJson(p));
    }

    // ---------------------------------------------------- Arquivos estáticos

    private static void estatico(HttpExchange ex) throws IOException {
        String caminho = ex.getRequestURI().getPath();
        String nome = caminho.equals("/") ? "index.html" : caminho.substring(1);

        String tipo = ARQUIVOS.get(nome);
        if (tipo == null) {
            responder(ex, 404, erro("Não encontrado."));
            return;
        }

        try (InputStream in = Servidor.class.getResourceAsStream("/public/" + nome)) {
            if (in == null) {
                responder(ex, 404, erro("Arquivo ausente: " + nome));
                return;
            }
            byte[] bytes = in.readAllBytes();
            ex.getResponseHeaders().set("Content-Type", tipo);
            ex.getResponseHeaders().set("Cache-Control", "no-cache");
            ex.sendResponseHeaders(200, bytes.length);
            ex.getResponseBody().write(bytes);
        } finally {
            ex.close();
        }
    }

    // ------------------------------------------------------------- Utilidades

    private static String lerCorpo(HttpExchange ex) throws IOException {
        return new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private static void responder(HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }

    private static String erro(String mensagem) {
        return "{\"erro\":\"" + escapar(mensagem) + "\"}";
    }

    private static String listaJson(List<Produto> lista) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < lista.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(produtoJson(lista.get(i)));
        }
        return sb.append(']').toString();
    }

    private static String produtoJson(Produto p) {
        return String.format(Locale.ROOT,
                "{\"id\":%d,\"nome\":\"%s\",\"preco\":%.2f,\"quantidade\":%d,\"estoqueMinimo\":%d,\"estoqueBaixo\":%b}",
                p.getId(), escapar(p.getNome()), p.getPreco(), p.getQuantidade(),
                p.getEstoqueMinimo(), p.isEstoqueBaixo());
    }

    private static String escapar(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.toString();
    }

    private static String desescapar(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != '\\' || i + 1 >= s.length()) {
                sb.append(c);
                continue;
            }
            char n = s.charAt(++i);
            switch (n) {
                case 'n' -> sb.append('\n');
                case 'r' -> sb.append('\r');
                case 't' -> sb.append('\t');
                case 'u' -> {
                    sb.append((char) Integer.parseInt(s.substring(i + 1, i + 5), 16));
                    i += 4;
                }
                default -> sb.append(n); // \" \\ \/
            }
        }
        return sb.toString();
    }

    // Leitura simples de JSON plano ({"campo": valor, ...}), sem bibliotecas externas
    private static String texto(String json, String campo) {
        Matcher m = Pattern.compile("\"" + campo + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
        if (!m.find()) throw new IllegalArgumentException("Campo obrigatório: " + campo);
        return desescapar(m.group(1));
    }

    private static double numero(String json, String campo) {
        Matcher m = Pattern.compile("\"" + campo + "\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)").matcher(json);
        if (!m.find()) throw new IllegalArgumentException("Campo numérico obrigatório: " + campo);
        return Double.parseDouble(m.group(1));
    }
}
