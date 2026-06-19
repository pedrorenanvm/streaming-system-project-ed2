package main;

import cliente.Cliente;
import model.Filme;
import model.GeradorFilmes;
import servidor.Servidor;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static Servidor servidor;
    private static Scanner  sc = new Scanner(System.in);

    private static final String[] NOMES_INVALIDOS = {
        "Vingadores DoomsDay", "Apenas um Show"
    };

    private record Perfil(String nome, String cat1, String cat2) {}

    private static final Perfil[] PERFIS = {
        new Perfil("Paulo Henrique",    "Ação",    "Ficção Científica"),
        new Perfil("Pedro Renan",   "Terror",  "Suspense"),
        new Perfil("James Goseling", "Romance", "Comédia")
    };

    private static class Acumulador {
        long somaCompCache = 0, qtdCache = 0;
        long somaCompSemIdx = 0, qtdSemIdx = 0;
        long somaCompComIdx = 0, qtdComIdx = 0;
        int  hits = 0, misses = 0;
    }

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        etapa0_inicializarServidor();
        List<Cliente> clientes = etapa1_cadastrarClientes();
        menuPrincipal(clientes);
    }

    private static void menuPrincipal(List<Cliente> clientes) {
        while (true) {
            UI.cabecalhoPrincipal();
            UI.secao("MENU PRINCIPAL");
            System.out.println(UI.AMARELO_B + "  [1]" + UI.RESET + " Ver catálogo por categoria");
            System.out.println(UI.AMARELO_B + "  [2]" + UI.RESET + " Login e busca de filme");
            System.out.println(UI.AMARELO_B + "  [3]" + UI.RESET + " Executar simulação completa (3 clientes · 20 consultas cada)");
            System.out.println(UI.AMARELO_B + "  [4]" + UI.RESET + " Sair");
            System.out.print(UI.CIANO + "\n  ▸ Opção: " + UI.RESET);

            String opcao = sc.nextLine().trim();
            switch (opcao) {
                case "1" -> etapaCatalogo();
                case "2" -> etapaLoginBusca(clientes);
                case "3" -> etapaSimulacaoCompleta(clientes);
                case "4" -> {
                    UI.cabecalhoPrincipal();
                    System.out.println(UI.VERDE_B + UI.centralizar("Obrigado por usar o UFERSA Streaming!") + UI.RESET);
                    UI.linha();
                    return;
                }
                default -> { /* opção inválida, reexibe o menu */ }
            }
        }
    }

    private static void etapa0_inicializarServidor() {
        UI.cabecalhoPrincipal();
        UI.secao("INICIALIZAÇÃO DO SERVIDOR");

        System.out.println(UI.CIANO + "  ► Populando servidor com 1.000 filmes..." + UI.RESET);
        servidor = new Servidor();
        servidor.inicializar();

        System.out.printf("    %s%-28s%s: %s%d%s filmes (Lista Ligada)\n",
            UI.BRANCO_B, "Armazenamento", UI.RESET, UI.AMARELO_B, servidor.getTotalFilmes(), UI.RESET);
        System.out.printf("    %s%-28s%s: %s%d%s posições | %s%d%s colisões (move-to-front)\n",
            UI.BRANCO_B, "Índice (Tabela Hash)", UI.RESET,
            UI.AMARELO_B, servidor.getTamanhoHash(), UI.RESET,
            UI.AMARELO_B, servidor.getColisoes(), UI.RESET);
        System.out.printf("    %s%-28s%s: vazia (popularidade global)\n",
            UI.BRANCO_B, "Splay do servidor", UI.RESET);

        UI.linha();
        UI.pausar(sc);
    }

    private static List<Cliente> etapa1_cadastrarClientes() {
        UI.secao("CADASTRO DOS CLIENTES");

        List<Cliente> clientes = new ArrayList<>();

        for (Perfil p : PERFIS) {
            Cliente c = new Cliente(p.nome(), servidor);
            servidor.processarLogin(p.nome());

            List<Filme> pool = poolPorCategorias(p.cat1(), p.cat2());
            int[] idsPreWarm = pool.subList(0, Math.min(50, pool.size()))
                                    .stream().mapToInt(Filme::getId).toArray();
            c.preAquecer(idsPreWarm);

            clientes.add(c);

            System.out.printf(UI.VERDE_B + "  ✔ %-15s" + UI.RESET +
                "perfil: %s%-20s%s cache: %s%d/50%s (colisões hash: %s%d%s)\n",
                p.nome(), UI.CIANO_B, p.cat1() + " + " + p.cat2(), UI.RESET,
                UI.AMARELO_B, c.getTamanhoCache(), UI.RESET,
                UI.AMARELO_B, c.getColisoesCache(), UI.RESET);
        }

        UI.linha();
        UI.pausar(sc);
        return clientes;
    }

    private static final int FILMES_POR_PAGINA = 10;

    private static void etapaCatalogo() {
        while (true) {
            UI.secao("CATÁLOGO — ESCOLHA UMA CATEGORIA");
            String[] categorias = GeradorFilmes.CATEGORIAS;
            for (int i = 0; i < categorias.length; i++) {
                int qtd = servidor.listarPorCategoria(categorias[i]).size();
                System.out.printf("  %s[%d]%s %-20s %s(%d filmes)%s\n",
                    UI.AMARELO_B, i + 1, UI.RESET, categorias[i], UI.CIANO, qtd, UI.RESET);
            }
            System.out.println(UI.CIANO + "  [0] Voltar ao menu principal" + UI.RESET);
            System.out.print(UI.AMARELO_B + "\n  ▸ Opção: " + UI.RESET);

            String opcao = sc.nextLine().trim();
            if (opcao.equals("0")) return;

            int idx;
            try { idx = Integer.parseInt(opcao) - 1; } catch (Exception e) { continue; }
            if (idx < 0 || idx >= categorias.length) continue;

            paginarCategoria(categorias[idx]);
        }
    }

    private static void paginarCategoria(String categoria) {
        List<Filme> filmes = servidor.listarPorCategoria(categoria);
        int totalPaginas = (int) Math.ceil(filmes.size() / (double) FILMES_POR_PAGINA);
        int pagina = 0;

        while (pagina < totalPaginas) {
            UI.secao(categoria.toUpperCase() + " — página " + (pagina + 1) + "/" + totalPaginas);

            int inicio = pagina * FILMES_POR_PAGINA;
            int fim    = Math.min(inicio + FILMES_POR_PAGINA, filmes.size());
            for (int i = inicio; i < fim; i++) {
                Filme f = filmes.get(i);
                System.out.printf(UI.AZUL + "  [%04d]" + UI.RESET + " %-40s %s(%d)%s\n",
                    f.getId(), f.getNome(), UI.CIANO, f.getAno(), UI.RESET);
            }

            System.out.println();
            if (pagina + 1 < totalPaginas) {
                System.out.println(UI.AMARELO_B + "  [ENTER]" + UI.RESET + " ver mais filmes   " +
                    UI.CIANO + "[qualquer tecla]" + UI.RESET + " voltar às categorias");
            } else {
                System.out.println(UI.VERDE_B + "  Fim da lista — " + UI.RESET +
                    UI.CIANO + "[ENTER]" + UI.RESET + " voltar às categorias");
            }
            System.out.print(UI.AMARELO_B + "  ▸ " + UI.RESET);

            String entrada = sc.nextLine();
            if (pagina + 1 < totalPaginas && entrada.isEmpty()) {
                pagina++;
            } else {
                return;
            }
        }
    }

    private static void etapaLoginBusca(List<Cliente> clientes) {
        while (true) {
            UI.secao("LOGIN");
            System.out.println(UI.BRANCO + "  Escolha um cliente para fazer login:" + UI.RESET);
            for (int i = 0; i < clientes.size(); i++) {
                System.out.printf("  %s[%d]%s %s\n", UI.AMARELO_B, i + 1, UI.RESET, clientes.get(i).getNome());
            }
            System.out.println(UI.CIANO + "  [0] Voltar ao menu principal" + UI.RESET);
            System.out.print(UI.AMARELO_B + "\n  ▸ Opção: " + UI.RESET);

            String opcao = sc.nextLine().trim();
            if (opcao.equals("0")) return;

            int idx;
            try { idx = Integer.parseInt(opcao) - 1; } catch (Exception e) { continue; }
            if (idx < 0 || idx >= clientes.size()) continue;

            Cliente cliente = clientes.get(idx);

            servidor.processarLogin(cliente.getNome());
            List<Filme> amostra = servidor.amostraCatalogo(5);
            UI.secao("LOGIN — " + cliente.getNome().toUpperCase());
            UI.exibirCatalogoLogin(cliente.getNome(), amostra);
            UI.pausar(sc);

            sessaoCliente(cliente);
        }
    }

    private static void sessaoCliente(Cliente cliente) {
        while (true) {
            UI.secao("LOGADO COMO: " + cliente.getNome().toUpperCase());
            System.out.println(UI.BRANCO + "  Digite o nome do filme, [cache], [perfil] ou [voltar]." + UI.RESET);
            System.out.print(UI.AMARELO_B + "\n  ▸ Buscar: " + UI.RESET);

            String entrada = sc.nextLine().trim();
            if (entrada.equalsIgnoreCase("voltar")) return;

            if (entrada.equalsIgnoreCase("cache")) {
                UI.secao("CACHE ATUAL");
                UI.exibirCache(cliente.getTop10Recentes(), cliente.getTamanhoCache(), 50);
                UI.pausar(sc);
                continue;
            }

            if (entrada.equalsIgnoreCase("perfil")) {
                UI.exibirPerfilCliente(cliente);
                UI.pausar(sc);
                continue;
            }

            if (entrada.isEmpty()) continue;

            // O usuário não decide indexação — isso é decisão interna do sistema.
            // Em uso real: cache primeiro; se MISS, servidor sempre busca com hash.
            Cliente.ResultadoConsulta res = cliente.buscar(entrada, true);
            UI.exibirResultadoBusca(res, 0, true, cliente.getLogRemovidos());
            UI.pausar(sc);
        }
    }

    private static void etapaSimulacaoCompleta(List<Cliente> clientes) {
        Acumulador acc = new Acumulador();

        for (int i = 0; i < clientes.size(); i++) {
            executarSimulacaoCliente(clientes.get(i), PERFIS[i], acc);
        }

        etapaAnaliseFinal(clientes, acc);
    }

    private static void executarSimulacaoCliente(Cliente cliente, Perfil perfil, Acumulador acc) {
        List<Filme> pool = poolPorCategorias(perfil.cat1(), perfil.cat2());

        List<String> nomesHit = nomesDoPool(pool, new int[]{2, 10, 18, 26, 34, 42});
        List<String> nomesSemIndice = nomesDoPool(pool, new int[]{100, 105, 110, 115, 120, 125});
        List<String> nomesComIndice = nomesDoPool(pool, new int[]{150, 155, 160, 165, 170, 175});

        UI.cabecalhoPrincipal();
        UI.secao("SIMULAÇÃO — CLIENTE: " + perfil.nome().toUpperCase() +
            " (" + perfil.cat1() + " + " + perfil.cat2() + ")");

        int consulta = 0;

        UI.subsecao("Grupo 1 — Consultas Inválidas (2)");
        for (String nome : NOMES_INVALIDOS) {
            consulta++;
            Cliente.ResultadoConsulta res = cliente.buscar(nome, true);
            UI.exibirResultadoBusca(res, consulta, true, cliente.getLogRemovidos());
        }
        UI.pausar(sc);

        UI.subsecao("Grupo 2 — Cache HIT / Tabela Hash do Cache (6)");
        for (String nome : nomesHit) {
            consulta++;
            Cliente.ResultadoConsulta res = cliente.buscar(nome, true);
            UI.exibirResultadoBusca(res, consulta, true, cliente.getLogRemovidos());
            if (res.cacheHit) { acc.somaCompCache += res.comparacoesCache; acc.qtdCache++; }
        }
        UI.pausar(sc);

        UI.subsecao("Grupo 3 — SEM Indexação (6) — varredura linear O(n)");
        for (String nome : nomesSemIndice) {
            consulta++;
            Cliente.ResultadoConsulta res = cliente.buscar(nome, false);
            UI.exibirResultadoBusca(res, consulta, false, cliente.getLogRemovidos());
            if (!res.cacheHit && !res.invalido) { acc.somaCompSemIdx += res.comparacoesServidor; acc.qtdSemIdx++; }
        }
        UI.pausar(sc);

        UI.subsecao("Grupo 4 — COM Indexação (6) — hash O(1) amortizado");
        for (String nome : nomesComIndice) {
            consulta++;
            Cliente.ResultadoConsulta res = cliente.buscar(nome, true);
            UI.exibirResultadoBusca(res, consulta, true, cliente.getLogRemovidos());
            if (!res.cacheHit && !res.invalido) { acc.somaCompComIdx += res.comparacoesServidor; acc.qtdComIdx++; }
        }

        acc.hits   += cliente.getTotalHits();
        acc.misses += cliente.getTotalMisses();

        System.out.println();
        UI.exibirCache(cliente.getTop10Recentes(), cliente.getTamanhoCache(), 50);

        UI.pausar(sc);
    }

    private static void etapaAnaliseFinal(List<Cliente> clientes, Acumulador acc) {
        for (Cliente c : clientes) {
            UI.exibirPerfilCliente(c);
            UI.linha();
            UI.pausar(sc);
        }

        UI.secao("POPULARIDADE GLOBAL (SPLAY DO SERVIDOR)");
        UI.exibirSplay("Filmes mais acessados na plataforma",
            servidor.getFilmeMaisPopular(), servidor.getTop10Frequentes(), true);
        UI.linha();
        UI.pausar(sc);

        servidor.getCamadaCom().exibirRelatorio();
        System.out.println();
        UI.linha();
        UI.pausar(sc);

        exibirResumoComparativo(acc);
        UI.pausar(sc);
    }

    private static void exibirResumoComparativo(Acumulador acc) {
        UI.secao("ANÁLISE COMPARATIVA FINAL (3 CLIENTES — 60 CONSULTAS)");

        int compMediaCache  = acc.qtdCache  > 0 ? (int) (acc.somaCompCache  / acc.qtdCache)  : 0;
        int compMediaSemIdx = acc.qtdSemIdx > 0 ? (int) (acc.somaCompSemIdx / acc.qtdSemIdx) : 0;
        int compMediaComIdx = acc.qtdComIdx > 0 ? (int) (acc.somaCompComIdx / acc.qtdComIdx) : 0;

        System.out.println();
        System.out.printf("  %sTotal de consultas%s: %s%d%s   %sHits%s: %s%d%s   %sMisses%s: %s%d%s\n",
            UI.BRANCO_B, UI.RESET, UI.AMARELO_B, acc.hits + acc.misses, UI.RESET,
            UI.VERDE_B, UI.RESET, UI.AMARELO_B, acc.hits, UI.RESET,
            UI.VERMELHO, UI.RESET, UI.AMARELO_B, acc.misses, UI.RESET);

        UI.linhaFina();
        System.out.printf("  %sCache (tabela hash do cliente)%s: %s%d%s comparações médias\n",
            UI.VERDE_B, UI.RESET, UI.AMARELO_B, compMediaCache, UI.RESET);
        System.out.printf("  %sSem índice (Lista Ligada)%s      : %s%d%s comparações médias\n",
            UI.VERMELHO, UI.RESET, UI.AMARELO_B, compMediaSemIdx, UI.RESET);
        System.out.printf("  %sCom índice (Tabela Hash)%s       : %s%d%s comparações médias\n",
            UI.VERDE_B, UI.RESET, UI.AMARELO_B, compMediaComIdx, UI.RESET);
        UI.linhaFina();

        System.out.println();
        System.out.println(UI.NEGRITO + UI.BRANCO_B + "  📊 Análise:" + UI.RESET);
        System.out.println(UI.BRANCO +
            "  • Cache vs. servidor: consultas atendidas pelo cache (tabela hash própria +\n" +
            "    lista autoajustável) custaram em média " + compMediaCache + " comparações — muito mais\n" +
            "    barato que qualquer consulta que precisa ir ao servidor." + UI.RESET);
        System.out.println(UI.AMARELO_B +
            "  • Com vs. sem índice: o hash reduziu o custo de " + compMediaSemIdx +
            " para " + compMediaComIdx + " comparações\n" +
            "    em média, confirmando a vantagem de O(1) amortizado sobre O(n) na lista ligada." + UI.RESET);
        System.out.println(UI.CIANO_B +
            "  • Política LRU: cada cliente evictou itens à medida que o cache (50 posições)\n" +
            "    encheu, sempre removendo o item há mais tempo sem acesso — visto nos logs\n" +
            "    de remoção de cada perfil." + UI.RESET);
        System.out.println(UI.MAGENTA +
            "  • Splay trees: cada cliente desenvolveu uma raiz de preferência alinhada ao\n" +
            "    seu perfil de consumo (categorias mais buscadas), enquanto a splay do\n" +
            "    servidor revelou os filmes mais populares entre TODOS os clientes." + UI.RESET);
        System.out.println(UI.VERDE_B +
            "  • Huffman: mensagens mais longas (sinopses completas) tiveram maior taxa de\n" +
            "    compressão; mensagens curtas (LOGIN_OK) podem até crescer, pois o overhead\n" +
            "    da árvore supera o ganho." + UI.RESET);
        System.out.println();
    }

    private static List<Filme> poolPorCategorias(String... categorias) {
        List<Filme> pool = new ArrayList<>();
        for (String c : categorias) pool.addAll(servidor.listarPorCategoria(c));
        return pool;
    }

    private static List<String> nomesDoPool(List<Filme> pool, int[] indices) {
        List<String> nomes = new ArrayList<>();
        for (int idx : indices) {
            if (idx < pool.size()) nomes.add(pool.get(idx).getNome());
        }
        return nomes;
    }
}
