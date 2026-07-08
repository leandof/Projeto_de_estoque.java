package org.example;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class ConexaoDB {


        // ── Configure aqui ────────────────────────────────────────────────────
        private static final String URL      = "jdbc:mysql://localhost:3306/estoque_de_brindes";
        private static final String USUARIO  = "root";
        private static final String SENHA    = "leo3434"; // ← troque aqui
        // ──────────────────────────────────────────────────────────────────────

        private static Connection conexao = null;

        // Construtor privado: ninguém instancia esta classe
        private ConexaoDB() {}

        /**
         * Retorna a conexão ativa. Cria uma nova se não existir ou estiver fechada.
         * Carrega o driver MySQL explicitamente (resolve o erro
         * "No suitable driver found" que apareceu no seu projeto).
         */
        public static Connection getConnection() throws SQLException {
            try {
                if (conexao == null || conexao.isClosed()) {
                    // Força o carregamento do driver — mesmo padrão que você já usa
                    Class.forName("com.mysql.cj.jdbc.Driver");
                    conexao = DriverManager.getConnection(URL, USUARIO, SENHA);
                    System.out.println(" Conexão com MySQL estabelecida.");
                }
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver MySQL não encontrado. Verifique o pom.xml.", e);
            }
            return conexao;
        }

        /** Fecha a conexão quando terminar de usar. */
        public static void fechar() {
            try {
                if (conexao != null && !conexao.isClosed()) {
                    conexao.close();
                    System.out.println("Conexão encerrada.");
                }
            } catch (SQLException e) {
                System.err.println("Erro ao fechar conexão: " + e.getMessage());
            }
        }


}
