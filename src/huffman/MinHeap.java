package huffman;

public class MinHeap {

    private NoHuffman[] heap;
    private int         tamanho;

    public MinHeap(int capacidade) {

        this.heap    = new NoHuffman[capacidade + 10];
        this.tamanho = 0;
    }

    public void inserir(NoHuffman no) {
        if (tamanho >= heap.length) {
            NoHuffman[] novo = new NoHuffman[heap.length * 2];
            System.arraycopy(heap, 0, novo, 0, heap.length);
            heap = novo;
        }
        heap[tamanho] = no;
        tamanho++;
        subir(tamanho - 1);
    }

    public NoHuffman removerMin() {
        if (tamanho == 0) return null;
        NoHuffman min = heap[0];
        tamanho--;
        heap[0] = heap[tamanho];
        heap[tamanho] = null;
        descer(0);
        return min;
    }

    public void construir() {
        for (int i = tamanho / 2 - 1; i >= 0; i--) {
            descer(i);
        }
    }

    public int tamanho() { return tamanho; }


    private void subir(int i) {
        while (i > 0) {
            int pai = (i - 1) / 2;
            if (heap[pai].frequencia > heap[i].frequencia) {
                trocar(i, pai);
                i = pai;
            } else break;
        }
    }

    private void descer(int i) {
        int menor = i;
        int esq   = 2 * i + 1;
        int dir   = 2 * i + 2;

        if (esq < tamanho && heap[esq].frequencia < heap[menor].frequencia) menor = esq;
        if (dir < tamanho && heap[dir].frequencia < heap[menor].frequencia) menor = dir;

        if (menor != i) {
            trocar(i, menor);
            descer(menor);
        }
    }

    private void trocar(int i, int j) {
        NoHuffman temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }
}
