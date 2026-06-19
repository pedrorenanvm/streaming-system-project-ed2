package lruCache;

import listaAutoajustavel.No;

public class TabelaHashCache {

    private int           M;
    private NoHashCache[] tabela;
    private int           totalItens;

    public TabelaHashCache(int tam) {
        this.M          = tam;
        this.tabela     = new NoHashCache[M];
        this.totalItens = 0;
    }

    private int hash(int chave) {
        return (chave & 0x7FFFFFFF) % M;
    }

    public void inserir(int id, No<ItemCache> refNo) {
        int h = hash(id);
        NoHashCache atual = tabela[h];
        while (atual != null) {
            if (atual.chave == id) return;
            atual = atual.proximo;
        }
        NoHashCache novo = new NoHashCache(id, refNo);
        novo.proximo = tabela[h];
        tabela[h]    = novo;
        totalItens++;
    }

    public No<ItemCache> buscarComIndice(int id, int[] comparacoes) {
        int h = hash(id);
        NoHashCache atual    = tabela[h];
        NoHashCache anterior = null;
        comparacoes[0] = 0;

        while (atual != null) {
            comparacoes[0]++;
            if (atual.chave == id) {
                if (anterior != null) {
                    anterior.proximo = atual.proximo;
                    atual.proximo    = tabela[h];
                    tabela[h]        = atual;
                }
                return atual.refLista;
            }
            anterior = atual;
            atual    = atual.proximo;
        }
        return null;
    }

    public boolean remover(int id) {
        int h = hash(id);
        NoHashCache atual    = tabela[h];
        NoHashCache anterior = null;

        while (atual != null) {
            if (atual.chave == id) {
                if (anterior == null) tabela[h]        = atual.proximo;
                else                  anterior.proximo = atual.proximo;
                totalItens--;
                return true;
            }
            anterior = atual;
            atual    = atual.proximo;
        }
        return false;
    }

    public int contarColisoes() {
        int col = 0;
        for (int i = 0; i < M; i++) {
            if (tabela[i] != null && tabela[i].proximo != null) {
                NoHashCache n = tabela[i].proximo;
                while (n != null) { col++; n = n.proximo; }
            }
        }
        return col;
    }

    public int getTotalItens()    { return totalItens; }
    public int getTamanhoTabela() { return M; }
}
