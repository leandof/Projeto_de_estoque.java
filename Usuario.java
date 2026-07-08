package org.example;

/**
 * CLASSE: Usuario
 * -------------------------------------------------------
 * Representa um usuário do sistema de estoque de brindes.
 * Espelha exatamente a tabela 'usuario' do seu banco MySQL:
 *
 *   id        INT AI PK
 *   nome      VARCHAR(100)
 *   setor     VARCHAR(50)
 *   matricula VARCHAR(20)
 *
 * COMO USAR:
 *   Usuario u = new Usuario("Ana", "Comercial", "98765");
 *   System.out.println(u.getNome());
 */
public class Usuario {

    // ── Atributos (espelham as colunas da tabela) ──────────────────────────
    private int    id;
    private String nome;
    private String setor;
    private String matricula;

    // ── Construtor vazio (necessário para preencher via ResultSet) ─────────
    public Usuario() {}

    // ── Construtor completo (sem id — MySQL gera automaticamente) ──────────
    public Usuario(String nome, String setor, String matricula) {
        this.nome      = nome;
        this.setor     = setor;
        this.matricula = matricula;
    }

    // ── Construtor com id (usado ao carregar do banco) ─────────────────────
    public Usuario(int id, String nome, String setor, String matricula) {
        this.id        = id;
        this.nome      = nome;
        this.setor     = setor;
        this.matricula = matricula;
    }

    // ── Getters ────────────────────────────────────────────────────────────
    public int    getId()        { return id; }
    public String getNome()      { return nome; }
    public String getSetor()     { return setor; }
    public String getMatricula() { return matricula; }

    // ── Setters ────────────────────────────────────────────────────────────
    public void setId(int id)               { this.id        = id; }
    public void setNome(String nome)        { this.nome      = nome; }
    public void setSetor(String setor)      { this.setor     = setor; }
    public void setMatricula(String mat)    { this.matricula = mat; }

    // ── toString: exibe o usuário de forma legível ─────────────────────────
    @Override
    public String toString() {
        return String.format("Usuario[id=%d | nome='%s' | setor='%s' | matricula='%s']",
                id, nome, setor, matricula);
    }
}