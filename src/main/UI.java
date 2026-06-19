package main;

import cliente.Cliente;
import listaAutoajustavel.No;
import lruCache.ItemCache;
import splayTree.NoSplay;

import java.util.List;

public class UI {

    public static final String RESET   = "\u001B[0m";
    public static final String NEGRITO = "\u001B[1m";

    public static final String VERMELHO = "\u001B[31m";
    public static final String VERDE    = "\u001B[32m";
    public static final String AMARELO  = "\u001B[33m";
    public static final String AZUL     = "\u001B[34m";
    public static final String MAGENTA  = "\u001B[35m";
    public static final String CIANO    = "\u001B[36m";
    public static final String BRANCO   = "\u001B[37m";

    public static final String VERDE_B   = "\u001B[92m";
    public static final String AMARELO_B = "\u001B[93m";
    public static final String AZUL_B    = "\u001B[94m";
    public static final String CIANO_B   = "\u001B[96m";
    public static final String BRANCO_B  = "\u001B[97m";

    public static final String BG_AZUL     = "\u001B[44m";
    public static final String BG_VERDE    = "\u001B[42m";
    public static final String BG_VERMELHO = "\u001B[41m";
    public static final String BG_MAGENTA  = "\u001B[45m";

    private static final int LARGURA = 76;

    public static void limpar() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public static void linha() {
        System.out.println(AZUL + "─".repeat(LARGURA) + RESET);
    }

    public static void linhaFina() {
        System.out.println(CIANO + "·".repeat(LARGURA) + RESET);
    }

    public static void cabecalhoPrincipal() {
        limpar();
        linha();
        System.out.println(NEGRITO + AZUL_B + centralizar("▶  UFERSA STREAMING — OFFLINE 3  ◀") + RESET);
        System.out.println(CIANO + centralizar("Cache (Hash+Autoajustável) · Splay · Huffman") + RESET);
        linha();
    }

    public static void secao(String titulo) {
        System.out.println();
        System.out.println(NEGRITO + AMARELO_B + "  ◈ " + titulo + RESET);
        linhaFina();
    }

    public static void subsecao(String titulo) {
        System.out.println();
        System.out.println(NEGRITO + MAGENTA + "  ▹ " + titulo + RESET);
    }

    public static void bannerHit() {
        System.out.println(NEGRITO + BG_VERDE + "\u001B[30m" + centralizar("✔  CACHE HIT  ✔") + RESET);
    }

    public static void bannerMiss() {
        System.out.println(NEGRITO + BG_AZUL + BRANCO_B + centralizar("✦  CACHE MISS — consultando servidor  ✦") + RESET);
    }

    public static void bannerErro() {
        System.out.println(NEGRITO + BG_VERMELHO + BRANCO_B + centralizar("✘  FILME NÃO ENCONTRADO  ✘") + RESET);
    }

    public static void exibirResultadoBusca(Cliente.ResultadoConsulta res, int numero,
                                            boolean usouIndice, List<String> logRemovidos) {
        System.out.println();
        System.out.printf(NEGRITO + BRANCO_B + "  Consulta #%02d" + RESET +
            CIANO + " › Buscando: " + RESET + AMARELO_B + "\"%s\"\n" + RESET,
            numero, res.nomeBuscado);

        if (res.invalido) {
            bannerErro();
            System.out.println(VERMELHO + "  Filme não encontrado no catálogo." + RESET);

        } else if (res.cacheHit) {
            bannerHit();
            System.out.printf(VERDE_B + "  %-22s" + RESET + ": %s\n", "Filme", res.filme.getNome());
            System.out.printf(VERDE_B + "  %-22s" + RESET + ": %s%d%s comparações (Tabela Hash do cache)\n",
                "Comparações no cache", AMARELO_B, res.comparacoesCache, RESET);

        } else {
            bannerMiss();
            System.out.printf(AZUL_B + "  %-22s" + RESET + ": %s\n", "Filme", res.filme.getNome());
            String tipo = usouIndice ? "Com índice (Hash)" : "Sem índice (Lista Ligada)";
            String cor  = usouIndice ? VERDE_B : VERMELHO;
            System.out.printf(AZUL_B + "  %-22s" + RESET + ": " + cor + "%s" + RESET +
                " → " + AMARELO_B + "%d" + RESET + " comparações\n", "Servidor", tipo, res.comparacoesServidor);

            System.out.println(VERDE_B + "  ⊕ INSERIDO no cache: " + res.filme.getNome() + RESET);
            if (res.evictou && !logRemovidos.isEmpty()) {
                System.out.println(VERMELHO + "  ⊖ EVICTION (LRU): removido " +
                    logRemovidos.get(logRemovidos.size() - 1) + RESET);
            }
        }

        if (!res.invalido && res.recomendacao != null && !res.recomendacao.isEmpty()) {
            System.out.println(MAGENTA + "  ↳ " + res.recomendacao + RESET);
        }

        linhaFina();
    }

    public static void exibirCache(List<No<ItemCache>> topRecentes, int tamanhoAtual, int capacidade) {
        System.out.println(NEGRITO + CIANO_B +
            "  Cache (" + tamanhoAtual + "/" + capacidade + ") — ordenado por recência (MF):" + RESET);
        if (topRecentes.isEmpty()) {
            System.out.println(AMARELO + "  Cache vazio." + RESET);
            return;
        }
        int i = 1;
        for (No<ItemCache> no : topRecentes) {
            System.out.printf(AZUL + "  %2d. [ID:%4d] " + RESET + "%-38s" + CIANO + " (acessos: %d)\n" + RESET,
                i++, no.chave.filmId, truncar(no.chave.nome, 36), no.frequencia);
        }
    }

    public static void exibirRemovidos(List<String> removidos) {
        System.out.println(NEGRITO + VERMELHO + "  Itens removidos por LRU (" + removidos.size() + "):" + RESET);
        if (removidos.isEmpty()) {
            System.out.println(VERDE_B + "  Nenhuma remoção — cache não atingiu a capacidade." + RESET);
            return;
        }
        for (String r : removidos) {
            System.out.println(VERMELHO + "  ⊖ " + r + RESET);
        }
    }

    public static void exibirSplay(String titulo, NoSplay raiz, List<NoSplay> topN, boolean porFrequencia) {
        System.out.println(NEGRITO + AMARELO_B + "  " + titulo + RESET);
        if (raiz == null) {
            System.out.println(AMARELO + "  Árvore vazia — nenhum acesso registrado ainda." + RESET);
            return;
        }
        System.out.printf(VERDE_B + "  ★ Raiz (mais relevante agora): " + RESET + "%s (chave=%d, acessos=%d)\n",
            raiz.rotulo, raiz.chave, raiz.contadorAcessos);
        System.out.println(CIANO + "  Top " + topN.size() +
            (porFrequencia ? " por frequência:" : " mais próximos da raiz:") + RESET);
        int i = 1;
        for (NoSplay no : topN) {
            System.out.printf(AZUL + "  %2d. " + RESET + "%-30s" + CIANO + " (chave=%d, acessos=%d)\n" + RESET,
                i++, no.rotulo, no.chave, no.contadorAcessos);
        }
    }

    public static void exibirCatalogoLogin(String nomeCliente, List<model.Filme> amostra) {
        System.out.println(NEGRITO + VERDE_B + "  ✔ LOGIN_OK — bem-vindo(a), " + nomeCliente + "!" + RESET);
        System.out.println(CIANO + "  O servidor envia um catálogo simplificado:" + RESET);
        for (model.Filme f : amostra) {
            System.out.printf(AZUL + "    [%d, %s]\n" + RESET, f.getId(), f.getNome());
        }
        System.out.println();
    }

    public static void exibirPerfilCliente(cliente.Cliente cli) {
        secao("PERFIL DO CLIENTE: " + cli.getNome().toUpperCase());

        System.out.printf("  %sHits%s: %s%d%s   %sMisses%s: %s%d%s   %sCache%s: %d/50  %s(colisões hash: %d)%s\n",
            VERDE_B, RESET, AMARELO_B, cli.getTotalHits(), RESET,
            VERMELHO, RESET, AMARELO_B, cli.getTotalMisses(), RESET,
            CIANO_B, RESET, cli.getTamanhoCache(), CIANO, cli.getColisoesCache(), RESET);

        System.out.println();
        exibirCache(cli.getTop10Recentes(), cli.getTamanhoCache(), 50);

        System.out.println();
        exibirRemovidos(cli.getLogRemovidos());

        System.out.println();
        exibirSplay("Preferências (Splay de Categorias)", cli.getCategoriaFavorita(),
            cli.getTop5Preferencias(), true);
    }

    public static String centralizar(String texto) {
        int padding = (LARGURA - texto.length()) / 2;
        return " ".repeat(Math.max(0, padding)) + texto;
    }

    private static String truncar(String s, int max) {
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }

    public static void pausar(java.util.Scanner sc) {
        System.out.print(CIANO + "\n  Pressione ENTER para continuar..." + RESET);
        sc.nextLine();
    }
}
