package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CLASSE: UsuarioDAO
 * -------------------------------------------------------
 * Faz todas as operações SQL da tabela 'usuario'.
 * DAO = Data Access Object: uma classe por tabela.
 *
 * Operações disponíveis:
 *   inserir(u)          → INSERT
 *   buscarPorId(id)     → SELECT por ID
 *   buscarPorMatricula  → SELECT por matrícula
 *   listarTodos()       → SELECT *
 *   atualizar(u)        → UPDATE
 *   deletar(id)         → DELETE
 */
public class UsuarioDAO {

    // ── INSERIR ───────────────────────────────────────────────────────────

    /**
     * Insere um novo usuário no banco.
     * O id é gerado pelo MySQL (AUTO_INCREMENT) e salvo no objeto.
     *
     * Exemplo:
     *   Usuario u = new Usuario("Carlos", "TI", "54321");
     *   new UsuarioDAO().inserir(u);
     *   System.out.println("ID gerado: " + u.getId());
     */
    public void inserir(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO usuario (nome, setor, matricula) VALUES (?, ?, ?)";

        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getSetor());
            ps.setString(3, usuario.getMatricula());
            ps.executeUpdate();

            // Pega o id gerado automaticamente pelo MySQL
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    usuario.setId(rs.getInt(1));
                }
            }
            System.out.println("✅ Usuário inserido: " + usuario);
        }
    }

    // ── BUSCAR POR ID ─────────────────────────────────────────────────────

    /**
     * Busca um único usuário pelo ID.
     * Retorna null se não encontrar.
     *
     * Exemplo:
     *   Usuario u = new UsuarioDAO().buscarPorId(1);
     *   if (u != null) System.out.println(u.getNome());
     */
    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM usuario WHERE id = ?";

        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);  // converte a linha do banco em objeto
                }
            }
        }
        return null; // não encontrado
    }

    // ── BUSCAR POR MATRÍCULA ──────────────────────────────────────────────

    /**
     * Busca pelo número de matrícula (único por usuário).
     * Útil para login ou identificação.
     */
    public Usuario buscarPorMatricula(String matricula) throws SQLException {
        String sql = "SELECT * FROM usuario WHERE matricula = ?";

        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, matricula);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    // ── LISTAR TODOS ──────────────────────────────────────────────────────

    /**
     * Retorna todos os usuários cadastrados, em ordem de nome.
     *
     * Exemplo:
     *   List<Usuario> lista = new UsuarioDAO().listarTodos();
     *   for (Usuario u : lista) System.out.println(u);
     */
    public List<Usuario> listarTodos() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuario ORDER BY nome";

        try (Connection conn = ConexaoDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // ── LISTAR POR SETOR ──────────────────────────────────────────────────

    /**
     * Filtra usuários por setor.
     * Exemplo: listarPorSetor("Comercial")
     */
    public List<Usuario> listarPorSetor(String setor) throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuario WHERE setor = ? ORDER BY nome";

        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, setor);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // ── ATUALIZAR ─────────────────────────────────────────────────────────

    /**
     * Atualiza os dados de um usuário existente (pelo id).
     *
     * Exemplo:
     *   usuario.setSetor("Financeiro");
     *   new UsuarioDAO().atualizar(usuario);
     */
    public void atualizar(Usuario usuario) throws SQLException {
        String sql = "UPDATE usuario SET nome = ?, setor = ?, matricula = ? WHERE id = ?";

        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getSetor());
            ps.setString(3, usuario.getMatricula());
            ps.setInt   (4, usuario.getId());
            ps.executeUpdate();
            System.out.println("✅ Usuário atualizado: " + usuario);
        }
    }

    // ── DELETAR ───────────────────────────────────────────────────────────

    /**
     * Remove um usuário pelo ID.
     * ⚠️ Só funciona se o usuário não tiver movimentações vinculadas.
     */
    public void deletar(int id) throws SQLException {
        String sql = "DELETE FROM usuario WHERE id = ?";

        try (Connection conn = ConexaoDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int linhas = ps.executeUpdate();
            if (linhas > 0) System.out.println("✅ Usuário #" + id + " removido.");
            else            System.out.println("⚠️  Usuário #" + id + " não encontrado.");
        }
    }

    // ── MAPEADOR (ResultSet → Objeto) ─────────────────────────────────────

    /**
     * Converte uma linha do ResultSet em um objeto Usuario.
     * Chamado internamente por todos os métodos de busca.
     */
    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt   ("id"),
                rs.getString("nome"),
                rs.getString("setor"),
                rs.getString("matricula")
        );
    }
}