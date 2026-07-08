package org.example;

import java.time.LocalDateTime;

/**
 * CLASSE: Movimentacao
 * -------------------------------------------------------
 * Representa um registro de entrada ou saída do estoque.
 * Espelha a tabela 'movimentacao' do seu banco:
 *
 *   id                INT AI PK
 *   data_movimentacao DATETIME (auto)
 *   quantidade        INT
 *   tipo              VARCHAR(10) → "ENTRADA" ou "SAIDA"
 *   id_usuario        INT (FK → usuario)
 *   id_item           INT (FK → itens)
 */
public class Movimentacao {

    private int           id;
    private LocalDateTime dataMovimentacao;
    private int           quantidade;
    private String        tipo;        // "ENTRADA" ou "SAIDA"
    private int           idUsuario;
    private int           idItem;

    // Objetos carregados por JOIN (não vêm da tabela diretamente)
    private Usuario       usuario;
    private Item          item;

    public Movimentacao() {}

    public Movimentacao(int quantidade, String tipo, int idUsuario, int idItem) {
        this.quantidade = quantidade;
        this.tipo       = tipo.toUpperCase();
        this.idUsuario  = idUsuario;
        this.idItem     = idItem;
    }

    // Getters
    public int           getId()               { return id; }
    public LocalDateTime getDataMovimentacao() { return dataMovimentacao; }
    public int           getQuantidade()       { return quantidade; }
    public String        getTipo()             { return tipo; }
    public int           getIdUsuario()        { return idUsuario; }
    public int           getIdItem()           { return idItem; }
    public Usuario       getUsuario()          { return usuario; }
    public Item          getItem()             { return item; }

    // Setters
    public void setId(int id)                              { this.id               = id; }
    public void setDataMovimentacao(LocalDateTime dt)      { this.dataMovimentacao = dt; }
    public void setQuantidade(int quantidade)              { this.quantidade       = quantidade; }
    public void setTipo(String tipo)                       { this.tipo             = tipo; }
    public void setIdUsuario(int idUsuario)                { this.idUsuario        = idUsuario; }
    public void setIdItem(int idItem)                      { this.idItem           = idItem; }
    public void setUsuario(Usuario usuario)                { this.usuario          = usuario; }
    public void setItem(Item item)                         { this.item             = item; }

    @Override
    public String toString() {
        String nomeItem = item    != null ? item.getNome()    : "Item #"    + idItem;
        String nomeResp = usuario != null ? usuario.getNome() : "Usuário #" + idUsuario;
        return String.format("[%s] %s | %s | Qtd: %d | Por: %s",
                dataMovimentacao, tipo, nomeItem, quantidade, nomeResp);
    }
}