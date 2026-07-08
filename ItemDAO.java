package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CLASSE: ItemDAO
 * -------------------------------------------------------
 * Faz todas as operações SQL da tabela 'itens'.
 */
public class ItemDAO {

    // ── INSERIR ───────────────────────────────────────────────────────────
    public void inserir(Item item) throws SQLException {
        String sql = "INSERT INTO itens (nome, quantidade, valor) VALUES (?, ?, ?)";

        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, item.getNome());
            ps.setInt   (2, item.getQuantidade());
            ps.setDouble(3, item.getValor());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) item.setId(rs.getInt(1));
            }
            System.out.println("✅ Item inserido: " + item);
        }
    }

    // ── BUSCAR POR ID ─────────────────────────────────────────────────────
    public Item buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM itens WHERE id = ?";

        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    // ── LISTAR TODOS ──────────────────────────────────────────────────────
    public List<Item> listarTodos() throws SQLException {
        List<Item> lista = new ArrayList<>();
        String sql = "SELECT * FROM itens ORDER BY nome";

        try (Connection conn = ConexaoDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    // ── LISTAR COM ESTOQUE BAIXO ──────────────────────────────────────────
    /**
     * Retorna itens com quantidade igual a zero ou abaixo de um mínimo.
     * Útil para alertas de reposição.
     */
    public List<Item> listarEstoqueBaixo(int minimo) throws SQLException {
        List<Item> lista = new ArrayList<>();
        String sql = "SELECT * FROM itens WHERE quantidade <= ? ORDER BY quantidade";

        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, minimo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // ── ATUALIZAR QUANTIDADE (usado pelas movimentações) ──────────────────
    /**
     * Atualiza diretamente a quantidade de um item.
     * Recebe uma conexão externa para funcionar dentro de transações.
     */
    public void atualizarQuantidade(Connection conn, int idItem, int novaQtd) throws SQLException {
        String sql = "UPDATE itens SET quantidade = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, novaQtd);
            ps.setInt(2, idItem);
            ps.executeUpdate();
        }
    }

    // ── ATUALIZAR ITEM COMPLETO ───────────────────────────────────────────
    public void atualizar(Item item) throws SQLException {
        String sql = "UPDATE itens SET nome = ?, quantidade = ?, valor = ? WHERE id = ?";

        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, item.getNome());
            ps.setInt   (2, item.getQuantidade());
            ps.setDouble(3, item.getValor());
            ps.setInt   (4, item.getId());
            ps.executeUpdate();
            System.out.println("✅ Item atualizado: " + item);
        }
    }

    // ── DELETAR ───────────────────────────────────────────────────────────
    public void deletar(int id) throws SQLException {
        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM itens WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            System.out.println("✅ Item #" + id + " removido.");
        }
    }

    // ── MAPEADOR ──────────────────────────────────────────────────────────
    private Item mapear(ResultSet rs) throws SQLException {
        return new Item(
                rs.getInt   ("id"),
                rs.getString("nome"),
                rs.getInt   ("quantidade"),
                rs.getDouble("valor")
        );
    }
}