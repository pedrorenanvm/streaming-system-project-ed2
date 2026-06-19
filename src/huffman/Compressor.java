package huffman;
public class Compressor {

    public static class ResultadoCompressao {
        public final String  mensagemOriginal;
        public final String  bitsCodificados;
        public final String  mensagemDecodificada;
        public final int     bytesOriginais;
        public final double  bytesComprimidos;
        public final double  taxaCompressao;
        public final boolean compressaoEficiente;

        public ResultadoCompressao(String original, String bits, String decodificada) {
            this.mensagemOriginal    = original;
            this.bitsCodificados     = bits;
            this.mensagemDecodificada = decodificada;
            this.bytesOriginais      = original.length();
            this.bytesComprimidos    = bits.length() / 8.0;
            double reducao           = 1.0 - (bits.length() / (double)(original.length() * 8));
            this.taxaCompressao      = reducao * 100.0;
            this.compressaoEficiente = taxaCompressao > 0;
        }
    }

    public static ResultadoCompressao processar(String mensagem) {
        if (mensagem == null || mensagem.isEmpty()) {
            return new ResultadoCompressao("", "", "");
        }

        ArvoreHuffman arvore = new ArvoreHuffman();
        arvore.construir(mensagem);

        String bits         = arvore.codificar(mensagem);
        String decodificada = arvore.decodificar(bits);

        return new ResultadoCompressao(mensagem, bits, decodificada);
    }
}
