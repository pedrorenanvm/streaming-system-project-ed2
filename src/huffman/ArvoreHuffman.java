package huffman;

import java.util.HashMap;
import java.util.Map;

public class ArvoreHuffman {

    private NoHuffman            raiz;
    private Map<Character, String> tabela;

    public void construir(String texto) {
        if (texto == null || texto.isEmpty()) return;

        Map<Character, Integer> frequencias = calcularFrequencias(texto);
        raiz   = construirArvore(frequencias);
        tabela = new HashMap<>();
        gerarCodigos(raiz, "", tabela);
    }

    private Map<Character, Integer> calcularFrequencias(String texto) {
        Map<Character, Integer> freq = new HashMap<>();
        for (char c : texto.toCharArray()) {
            freq.put(c, freq.getOrDefault(c, 0) + 1);
        }
        return freq;
    }

    private NoHuffman construirArvore(Map<Character, Integer> frequencias) {
        MinHeap heap = new MinHeap(frequencias.size());
        for (Map.Entry<Character, Integer> entry : frequencias.entrySet()) {
            heap.inserir(new NoHuffman(entry.getKey(), entry.getValue()));
        }
        heap.construir();

        while (heap.tamanho() > 1) {
            NoHuffman x = heap.removerMin();
            NoHuffman y = heap.removerMin();
            NoHuffman z = new NoHuffman(x.frequencia + y.frequencia, x, y);
            heap.inserir(z);
        }
        return heap.removerMin();
    }

    private void gerarCodigos(NoHuffman no, String codigo, Map<Character, String> tab) {
        if (no == null) return;
        if (no.isFolha()) {
            tab.put(no.caractere, codigo.isEmpty() ? "0" : codigo);
            return;
        }
        gerarCodigos(no.esq, codigo + "0", tab);
        gerarCodigos(no.dir, codigo + "1", tab);
    }

    public String codificar(String texto) {
        if (tabela == null || texto == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : texto.toCharArray()) {
            String cod = tabela.get(c);
            if (cod != null) sb.append(cod);
        }
        return sb.toString();
    }

    public String decodificar(String codificado) {
        if (raiz == null || codificado == null || codificado.isEmpty()) return "";
        StringBuilder sb  = new StringBuilder();
        NoHuffman     atual = raiz;

        if (raiz.isFolha()) {
            for (int i = 0; i < codificado.length(); i++) sb.append(raiz.caractere);
            return sb.toString();
        }

        for (char bit : codificado.toCharArray()) {
            atual = (bit == '0') ? atual.esq : atual.dir;
            if (atual != null && atual.isFolha()) {
                sb.append(atual.caractere);
                atual = raiz;
            }
        }
        return sb.toString();
    }

    public Map<Character, String> getTabela() { return tabela; }
    public NoHuffman              getRaiz()   { return raiz;   }
}
