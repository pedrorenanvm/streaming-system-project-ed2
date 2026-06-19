package LinkedList;

import model.Filme;

public class ListaLigada {

    public static class No {
        public Filme filme;
        public No    proximo;

        public No(Filme f) {
            this.filme   = f;
            this.proximo = null;
        }
    }

    private No  cabeca;
    private int tamanho;

    public ListaLigada() {
        this.cabeca  = null;
        this.tamanho = 0;
    }

    public No inserir(Filme filme) {
        No novo = new No(filme);
        if (cabeca == null) {
            cabeca = novo;
        } else {
            No atual = cabeca;
            while (atual.proximo != null) atual = atual.proximo;
            atual.proximo = novo;
        }
        tamanho++;
        return novo;
    }

    public Filme buscarSemIndice(int id, int[] comparacoes) {
        No atual = cabeca;
        comparacoes[0] = 0;
        while (atual != null) {
            comparacoes[0]++;
            if (atual.filme.getId() == id) return atual.filme;
            atual = atual.proximo;
        }
        return null;
    }

    public int getTamanho() { return tamanho; }
    public No  getCabeca()  { return cabeca;  }
}
