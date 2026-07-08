package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CLASSE: MovimentacaoDAO
 * -------------------------------------------------------
 * Faz todas as operações SQL da tabela 'movimentacao'.
 * Usa JOIN para trazer o nome do usuário e do item junto.
 */
public class MovimentacaoDAO {

    // ── REGISTRAR (ENTRADA ou SAÍDA com transação) ────────────────────────

    /**
     * Registra uma movimentação e atualiza o estoque em uma transação.
     * Se qualquer etapa falhar, tudo é desfeito (rollback).
     *
     * Esta é a versão melhorada do método que você já tem em
     * Estoque_De_Controle.registrarMovimentacao().
     */
    public void registrar(int idUsuario, int idItem, int quantidade, String tipo)
            throws SQLException {

        // Validação básica antes de tocar no banco
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        if (!tipo.equalsIgnoreCase("ENTRADA") && !tipo.equalsIgnoreCase("SAIDA"))
            throw new IllegalArgumentException("Tipo deve ser 'ENTRADA' ou 'SAIDA'.");

        Connection conn = ConexaoDB.getConnection();
        try {
            conn.setAutoCommit(false); // INICIA transação

            // ── Passo 1: busca o item atual ────────────────────────────────
            Item item = new ItemDAO().buscarPorId(idItem);
            if (item == null) throw new SQLException("Item #" + idItem + " não encontrado.");

            int estoqueAtual = item.getQuantidade();

            // ── Validação de saída: não pode ser maior que o estoque ───────
            if (tipo.equalsIgnoreCase("SAIDA") && quantidade > estoqueAtual) {
                throw new IllegalStateException(
                        "Estoque insuficiente para '" + item.getNome() +
                                "'. Disponível: " + estoqueAtual + ", Solicitado: " + quantidade);
            }

            // ── Passo 2: registra no histórico (tabela movimentacao) ───────
            String sqlMov = "INSERT INTO movimentacao (quantidade, tipo, id_usuario, id_item) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlMov)) {
                ps.setInt   (1, quantidade);
                ps.setString(2, tipo.toUpperCase());
                ps.setInt   (3, idUsuario);
                ps.setInt   (4, idItem);
                ps.executeUpdate();
            }

            // ── Passo 3: atualiza a quantidade no estoque ──────────────────
            int novaQtd = tipo.equalsIgnoreCase("ENTRADA")
                    ? estoqueAtual + quantidade
                    : estoqueAtual - quantidade;

            new ItemDAO().atualizarQuantidade(conn, idItem, novaQtd);

            conn.commit(); // ✅ CONFIRMA as duas operações juntas
            System.out.printf("✅ Movimentação de %s registrada! Estoque '%s': %d → %d%n",
                    tipo, item.getNome(), estoqueAtual, novaQtd);

        } catch (Exception e) {
            conn.rollback(); // ❌ DESFAZ se qualquer coisa deu errado
            System.err.println("❌ Erro! Operação desfeita: " + e.getMessage());
            throw e instanceof SQLException ? (SQLException) e
                    : new SQLException("Erro na movimentação.", e);
        } finally {
            conn.setAutoCommit(true);
        }
    }

    // ── LISTAR TODAS ──────────────────────────────────────────────────────

    /**
     * Lista todas as movimentações com nome do usuário e do item (JOIN).
     */
    public List<Movimentacao> listarTodas() throws SQLException {
        List<Movimentacao> lista = new ArrayList<>();
        String sql = """
                SELECT m.*, u.nome AS nome_usuario, i.nome AS nome_item
                FROM movimentacao m
                LEFT JOIN usuario u ON u.id = m.id_usuario
                LEFT JOIN itens   i ON i.id = m.id_item
                ORDER BY m.data_movimentacao DESC
                """;

        try (Connection conn = ConexaoDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    // ── LISTAR POR USUÁRIO ────────────────────────────────────────────────

    /**
     * Retorna o histórico de movimentações de um usuário específico.
     * Útil para auditar o que cada pessoa fez.
     */
    public List<Movimentacao> listarPorUsuario(int idUsuario) throws SQLException {
        List<Movimentacao> lista = new ArrayList<>();
        String sql = """
                SELECT m.*, u.nome AS nome_usuario, i.nome AS nome_item
                FROM movimentacao m
                LEFT JOIN usuario u ON u.id = m.id_usuario
                LEFT JOIN itens   i ON i.id = m.id_item
                WHERE m.id_usuario = ?
                ORDER BY m.data_movimentacao DESC
                """;

        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // ── LISTAR POR ITEM ───────────────────────────────────────────────────

    /**
     * Retorna o histórico de movimentações de um item específico.
     */
    public List<Movimentacao> listarPorItem(int idItem) throws SQLException {
        List<Movimentacao> lista = new ArrayList<>();
        String sql = """
                SELECT m.*, u.nome AS nome_usuario, i.nome AS nome_item
                FROM movimentacao m
                LEFT JOIN usuario u ON u.id = m.id_usuario
                LEFT JOIN itens   i ON i.id = m.id_item
                WHERE m.id_item = ?
                ORDER BY m.data_movimentacao DESC
                """;

        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idItem);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // ── MAPEADOR ──────────────────────────────────────────────────────────
    private Movimentacao mapear(ResultSet rs) throws SQLException {
        Movimentacao m = new Movimentacao();
        m.setId(rs.getInt("id"));
        m.setQuantidade(rs.getInt("quantidade"));
        m.setTipo(rs.getString("tipo"));
        m.setIdUsuario(rs.getInt("id_usuario"));
        m.setIdItem(rs.getInt("id_item"));

        Timestamp dt = rs.getTimestamp("data_movimentacao");
        if (dt != null) m.setDataMovimentacao(dt.toLocalDateTime());

        // Dados do JOIN: nome do usuário e do item
        String nomeUsuario = rs.getString("nome_usuario");
        if (nomeUsuario != null) {
            Usuario u = new Usuario();
            u.setId(m.getIdUsuario());
            u.setNome(nomeUsuario);
            m.setUsuario(u);
        }
        String nomeItem = rs.getString("nome_item");
        if (nomeItem != null) {
            Item i = new Item();
            i.setId(m.getIdItem());
            i.setNome(nomeItem);
            m.setItem(i);
        }
        return m;
    }
}