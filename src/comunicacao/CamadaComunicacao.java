package comunicacao;

import huffman.Compressor;
import huffman.Compressor.ResultadoCompressao;

import java.util.ArrayList;
import java.util.List;

public class CamadaComunicacao {

    public static String msgLogin(String usuario) {
        return "LOGIN:" + usuario;
    }

    public static String msgLoginOk() {
        return "LOGIN_OK";
    }

    public static String msgGet(int idFilme) {
        return "GET /filme/" + idFilme;
    }

    public static String msgFilme(int id, String nome, int ano, String categoria, String sinopse) {
        return "FILME:" + id + "|" + nome + "|" + ano + "|" + categoria + "|" + sinopse;
    }

    public static String msgRecomendacao(int id, String nome) {
        return "RECOMENDACAO:" + id + "|" + nome;
    }

    public static String msgErro(int id) {
        return "ERRO:FILME_NAO_ENCONTRADO|ID=" + id;
    }

    private final List<ResultadoCompressao> historico = new ArrayList<>();

    public String transmitir(String mensagem, boolean exibir) {
        ResultadoCompressao res = Compressor.processar(mensagem);
        historico.add(res);

        if (exibir) {
            exibirTransmissao(res);
        }

        return res.mensagemDecodificada;
    }

    public static void exibirTransmissao(ResultadoCompressao res) {
        System.out.println("    ┌─ Transmissão Huffman ─────────────────────────────");
        System.out.printf( "    │  Mensagem    : \"%s\"\n",
            truncar(res.mensagemOriginal, 55));
        System.out.printf( "    │  Original    : %d chars × 8 = %d bits\n",
            res.bytesOriginais, res.bytesOriginais * 8);
        System.out.printf( "    │  Comprimido  : %d bits (≈ %.1f bytes)\n",
            res.bitsCodificados.length(), res.bytesComprimidos);
        System.out.printf( "    │  Compressão  : %+.1f%%  %s\n",
            res.taxaCompressao,
            res.compressaoEficiente ? "✔ eficiente" : "⚠ overhead (msg curta)");
        System.out.println("    └───────────────────────────────────────────────────");
    }

    public void exibirRelatorio() {
        System.out.println();
        System.out.println("  ══════════════════════════════════════════════════════════");
        System.out.println("  RELATÓRIO DE COMPRESSÃO HUFFMAN");
        System.out.println("  ══════════════════════════════════════════════════════════");

        if (historico.isEmpty()) {
            System.out.println("  Nenhuma mensagem transmitida.");
            return;
        }

        int    totalOriginalBits   = 0;
        double totalComprimidoBits = 0;

        System.out.printf("  %-48s %8s %8s %8s\n",
            "Mensagem", "Orig(B)", "Comp(B)", "Redução");
        System.out.println("  " + "─".repeat(76));

        for (ResultadoCompressao r : historico) {
            String msg = truncar(r.mensagemOriginal, 46);
            System.out.printf("  %-48s %8d %8.1f %7.1f%%\n",
                msg, r.bytesOriginais, r.bytesComprimidos, r.taxaCompressao);
            totalOriginalBits   += r.bytesOriginais * 8;
            totalComprimidoBits += r.bitsCodificados.length();
        }

        System.out.println("  " + "─".repeat(76));

        double totalOrigBytes = totalOriginalBits / 8.0;
        double totalCompBytes = totalComprimidoBits / 8.0;
        double reducaoTotal   = (1.0 - totalComprimidoBits / totalOriginalBits) * 100;

        System.out.printf("  %-48s %8.0f %8.1f %7.1f%%\n",
            "TOTAL (" + historico.size() + " mensagens)",
            totalOrigBytes, totalCompBytes, reducaoTotal);
        System.out.println();
        System.out.println("  Nota: mensagens curtas (< ~10 chars) podem ter overhead,");
        System.out.println("  pois a tabela Huffman tem custo fixo. Ganho real ocorre em");
        System.out.println("  mensagens longas (sinopses, payloads completos de filmes).");
    }

    private static String truncar(String s, int max) {
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}
