package listaAutoajustavel;

import java.util.ArrayList;
import java.util.List;

public class ListaAutoajustavel<T> {

    private No<T> primeiro;
    private No<T> ultimo;
    private int   tamanho;

    public ListaAutoajustavel() {
        this.primeiro = null;
        this.ultimo   = null;
        this.tamanho  = 0;
    }

    public No<T> inserirNoInicio(T chave) {
        No<T> novo = new No<>(chave);
        novo.frequencia = 1;
        novo.proximo  = primeiro;
        novo.anterior = null;
        if (primeiro != null) primeiro.anterior = novo;
        primeiro = novo;
        if (ultimo == null) ultimo = novo;
        tamanho++;
        return novo;
    }

    public void moverParaFrente(No<T> no) {
        no.frequencia++;
        if (no == primeiro) return;

        if (no.anterior != null) no.anterior.proximo = no.proximo;
        if (no.proximo  != null) no.proximo.anterior = no.anterior;
        else ultimo = no.anterior;

        no.anterior = null;
        no.proximo  = primeiro;
        if (primeiro != null) primeiro.anterior = no;
        primeiro = no;
    }

    public No<T> removerUltimo() {
        if (ultimo == null) return null;
        No<T> removido = ultimo;

        if (primeiro == ultimo) {
            primeiro = null;
            ultimo   = null;
        } else {
            ultimo = removido.anterior;
            ultimo.proximo = null;
        }
        removido.anterior = null;
        removido.proximo  = null;
        tamanho--;
        return removido;
    }

    public List<No<T>> getTopN(int n) {
        List<No<T>> lista = new ArrayList<>();
        No<T> atual = primeiro;
        int c = 0;
        while (atual != null && c < n) {
            lista.add(atual);
            atual = atual.proximo;
            c++;
        }
        return lista;
    }

    public int   tamanho()     { return tamanho;  }
    public No<T> getPrimeiro() { return primeiro; }
    public No<T> getUltimo()   { return ultimo;   }
}
