package org.example;

/**
 * CLASSE: Item
 * -------------------------------------------------------
 * Representa um produto/brinde do estoque.
 * Espelha a tabela 'itens' do seu banco:
 *
 *   id         INT AI PK
 *   nome       VARCHAR(...)
 *   quantidade INT
 *   valor      DECIMAL
 */
public class Item {

    private int    id;
    private String nome;
    private int    quantidade;
    private double valor;

    public Item() {}

    public Item(String nome, int quantidade, double valor) {
        this.nome       = nome;
        this.quantidade = quantidade;
        this.valor      = valor;
    }

    public Item(int id, String nome, int quantidade, double valor) {
        this.id         = id;
        this.nome       = nome;
        this.quantidade = quantidade;
        this.valor      = valor;
    }

    public int    getId()         { return id; }
    public String getNome()       { return nome; }
    public int    getQuantidade() { return quantidade; }
    public double getValor()      { return valor; }

    public void setId(int id)               { this.id         = id; }
    public void setNome(String nome)        { this.nome       = nome; }
    public void setQuantidade(int qtd)      { this.quantidade = qtd; }
    public void setValor(double valor)      { this.valor      = valor; }

    @Override
    public String toString() {
        return String.format("Item[id=%d | nome='%s' | qtd=%d | valor=R$%.2f]",
                id, nome, quantidade, valor);
    }
}