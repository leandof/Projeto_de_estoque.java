package org.example;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * CLASSE: Main
 * -------------------------------------------------------
 * Ponto de entrada do sistema. Substitui o Main.java que
 * você já tem, adicionando menu completo com todas as
 * funcionalidades integradas.
 *
 * Para executar: botão direito → Run 'Main.main()'
 */
public class Main {

    private static final Scanner sc          = new Scanner(System.in);
    private static final UsuarioDAO     usuarioDAO     = new UsuarioDAO();
    private static final ItemDAO        itemDAO        = new ItemDAO();
    private static final MovimentacaoDAO movDAO        = new MovimentacaoDAO();

    public static void main(String[] args) {
        System.out.println("============================================");
        System.out.println("   SISTEMA DE ESTOQUE DE BRINDES v2.0      ");
        System.out.println("============================================");

        boolean rodando = true;
        while (rodando) {
            menuPrincipal();
            String op = sc.nextLine().trim();
            try {
                switch (op) {
                    case "1" -> menuUsuarios();
                    case "2" -> menuItens();
                    case "3" -> menuMovimentacoes();
                    case "4" -> menuRelatorio();
                    case "0" -> { rodando = false; System.out.println("Até logo!"); }
                    default  -> System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("⚠️  " + e.getMessage());
            } catch (SQLException e) {
                System.out.println(" Erro no banco: " + e.getMessage());
            }
        }
    }

    // ── MENU PRINCIPAL ────────────────────────────────────────────────────
    static void menuPrincipal() {
        System.out.println("\n--- MENU PRINCIPAL ---");
        System.out.println("1. Usuários");
        System.out.println("2. Itens / Brindes");
        System.out.println("3. Movimentações (Entrada/Saída)");
        System.out.println("4. Relatório geral");
        System.out.println("0. Sair");
        System.out.print("Opção: ");
    }

    // ── MENU USUÁRIOS ─────────────────────────────────────────────────────
    static void menuUsuarios() throws SQLException {
        System.out.println("\n-- USUÁRIOS --");
        System.out.println("1. Listar todos");
        System.out.println("2. Buscar por ID");
        System.out.println("3. Cadastrar usuário");
        System.out.println("4. Atualizar usuário");
        System.out.println("5. Remover usuário");
        System.out.print("Opção: ");

        switch (sc.nextLine().trim()) {

            case "1" -> {
                List<Usuario> lista = usuarioDAO.listarTodos();
                if (lista.isEmpty()) System.out.println("Nenhum usuário cadastrado.");
                else lista.forEach(u -> System.out.println("  " + u));
            }

            case "2" -> {
                System.out.print("ID: ");
                int id = Integer.parseInt(sc.nextLine().trim());
                Usuario u = usuarioDAO.buscarPorId(id);
                System.out.println(u != null ? "  " + u : "Usuário não encontrado.");
            }

            case "3" -> {
                System.out.print("Nome: ");      String nome = sc.nextLine().trim();
                System.out.print("Setor: ");     String setor = sc.nextLine().trim();
                System.out.print("Matrícula: "); String mat = sc.nextLine().trim();
                usuarioDAO.inserir(new Usuario(nome, setor, mat));
            }

            case "4" -> {
                System.out.print("ID do usuário a atualizar: ");
                int id = Integer.parseInt(sc.nextLine().trim());
                Usuario u = usuarioDAO.buscarPorId(id);
                if (u == null) { System.out.println("Não encontrado."); return; }

                System.out.print("Novo nome [" + u.getNome() + "]: ");
                String nome = sc.nextLine().trim();
                if (!nome.isEmpty()) u.setNome(nome);

                System.out.print("Novo setor [" + u.getSetor() + "]: ");
                String setor = sc.nextLine().trim();
                if (!setor.isEmpty()) u.setSetor(setor);

                System.out.print("Nova matrícula [" + u.getMatricula() + "]: ");
                String mat = sc.nextLine().trim();
                if (!mat.isEmpty()) u.setMatricula(mat);

                usuarioDAO.atualizar(u);
            }

            case "5" -> {
                System.out.print("ID do usuário a remover: ");
                usuarioDAO.deletar(Integer.parseInt(sc.nextLine().trim()));
            }
        }
    }

    // ── MENU ITENS ────────────────────────────────────────────────────────
    static void menuItens() throws SQLException {
        System.out.println("\n-- ITENS / BRINDES --");
        System.out.println("1. Listar todos");
        System.out.println("2. Buscar por ID");
        System.out.println("3. Cadastrar item");
        System.out.println("4. Alertas de estoque baixo");
        System.out.print("Opção: ");

        switch (sc.nextLine().trim()) {

            case "1" -> {
                List<Item> lista = itemDAO.listarTodos();
                if (lista.isEmpty()) System.out.println("Nenhum item cadastrado.");
                else lista.forEach(i -> System.out.println("  " + i));
            }

            case "2" -> {
                System.out.print("ID: ");
                Item item = itemDAO.buscarPorId(Integer.parseInt(sc.nextLine().trim()));
                System.out.println(item != null ? "  " + item : "Item não encontrado.");
            }

            case "3" -> {
                System.out.print("Nome: ");       String nome = sc.nextLine().trim();
                System.out.print("Quantidade: "); int qtd = Integer.parseInt(sc.nextLine().trim());
                System.out.print("Valor R$: ");   double val = Double.parseDouble(sc.nextLine().trim().replace(",", "."));
                itemDAO.inserir(new Item(nome, qtd, val));
            }

            case "4" -> {
                System.out.print("Quantidade mínima para alerta: ");
                int min = Integer.parseInt(sc.nextLine().trim());
                List<Item> baixo = itemDAO.listarEstoqueBaixo(min);
                if (baixo.isEmpty()) System.out.println("Todos os itens estão acima de " + min + " unidades.");
                else { System.out.println("⚠️  Itens com estoque baixo:"); baixo.forEach(i -> System.out.println("  " + i)); }
            }
        }
    }

    // ── MENU MOVIMENTAÇÕES ────────────────────────────────────────────────
    static void menuMovimentacoes() throws SQLException {
        System.out.println("\n-- MOVIMENTAÇÕES --");
        System.out.println("1. Registrar ENTRADA");
        System.out.println("2. Registrar SAÍDA");
        System.out.println("3. Histórico geral");
        System.out.println("4. Histórico por usuário");
        System.out.println("5. Histórico por item");
        System.out.print("Opção: ");

        switch (sc.nextLine().trim()) {

            case "1", "2" -> {
                String tipo = sc.nextLine().trim().equals("1") ? "ENTRADA" : "SAIDA";
                // a leitura do tipo já aconteceu no switch — relemos os dados:
                System.out.print("ID do Item: ");
                int idItem = Integer.parseInt(sc.nextLine().trim());
                System.out.print("Quantidade: ");
                int qtd = Integer.parseInt(sc.nextLine().trim());
                System.out.print("ID do Usuário responsável: ");
                int idUsr = Integer.parseInt(sc.nextLine().trim());
                movDAO.registrar(idUsr, idItem, qtd, tipo);
            }

            case "3" -> movDAO.listarTodas().forEach(m -> System.out.println("  " + m));

            case "4" -> {
                System.out.print("ID do Usuário: ");
                int id = Integer.parseInt(sc.nextLine().trim());
                List<Movimentacao> lista = movDAO.listarPorUsuario(id);
                if (lista.isEmpty()) System.out.println("Nenhuma movimentação encontrada.");
                else lista.forEach(m -> System.out.println("  " + m));
            }

            case "5" -> {
                System.out.print("ID do Item: ");
                int id = Integer.parseInt(sc.nextLine().trim());
                List<Movimentacao> lista = movDAO.listarPorItem(id);
                if (lista.isEmpty()) System.out.println("Nenhuma movimentação encontrada.");
                else lista.forEach(m -> System.out.println("  " + m));
            }
        }
    }

    // ── RELATÓRIO GERAL ───────────────────────────────────────────────────
    static void menuRelatorio() throws SQLException {
        System.out.println("\n========== RELATÓRIO GERAL ==========");

        List<Item> itens = itemDAO.listarTodos();
        double valorTotal = itens.stream().mapToDouble(i -> i.getValor() * i.getQuantidade()).sum();
        System.out.printf("Total de itens cadastrados : %d%n", itens.size());
        System.out.printf("Valor total em estoque     : R$ %.2f%n", valorTotal);

        List<Item> baixo = itemDAO.listarEstoqueBaixo(5);
        System.out.printf("Itens com estoque <= 5     : %d%n", baixo.size());

        List<Usuario> usuarios = usuarioDAO.listarTodos();
        System.out.printf("Usuários cadastrados       : %d%n", usuarios.size());

        List<Movimentacao> movs = movDAO.listarTodas();
        long entradas = movs.stream().filter(m -> m.getTipo().equals("ENTRADA")).count();
        long saidas   = movs.stream().filter(m -> m.getTipo().equals("SAIDA")).count();
        System.out.printf("Total de movimentações     : %d (E:%d / S:%d)%n",
                movs.size(), entradas, saidas);
        System.out.println("=====================================");
    }
}