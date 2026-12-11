package feira.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Conexao {

    public static Connection getConexao() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:feira.db");
    }

    public static void criarTabela() {
        String sql = "CREATE TABLE IF NOT EXISTS produto ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nome TEXT NOT NULL, "
                + "preco REAL NOT NULL, "
                + "quantidade INTEGER NOT NULL, "
                + "estoque_minimo INTEGER NOT NULL)";

        try (Connection conn = getConexao(); Statement st = conn.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            System.out.println("Erro ao criar tabela: " + e.getMessage());
        }
    }
}
