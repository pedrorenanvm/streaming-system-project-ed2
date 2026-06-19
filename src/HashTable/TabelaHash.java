package HashTable;

import LinkedList.ListaLigada;
import model.Filme;

public class TabelaHash {

    private int     M;
    private NoHash[] tabela;
    private int     totalItens;

    public TabelaHash(int tam) {
        this.M          = tam;
        this.tabela     = new NoHash[M];
        this.totalItens = 0;
    }

    private int hash(int chave) {
        return (chave & 0x7FFFFFFF) % M;
    }

    public void inserir(int id, ListaLigada.No refNo) {
        int h = hash(id);
        NoHash atual = tabela[h];

        while (atual != null) {
            if (atual.chave == id) return;
            atual = atual.proximo;
        }

        NoHash novo = new NoHash(id, refNo);
        novo.proximo = tabela[h];
        tabela[h]   = novo;
        totalItens++;
    }

    public Filme buscarComIndice(int id, int[] comparacoes) {
        int   h        = hash(id);
        NoHash atual   = tabela[h];
        NoHash anterior = null;
        comparacoes[0] = 0;

        while (atual != null) {
            comparacoes[0]++;
            if (atual.chave == id) {
                // ── Move-to-front (autoajuste) ──
                if (anterior != null) {
                    anterior.proximo = atual.proximo;
                    atual.proximo    = tabela[h];
                    tabela[h]        = atual;
                }
                return atual.refListaLigada.filme;
            }
            anterior = atual;
            atual    = atual.proximo;
        }
        return null;
    }

    public boolean remover(int id) {
        int   h        = hash(id);
        NoHash atual   = tabela[h];
        NoHash anterior = null;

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
                NoHash n = tabela[i].proximo;
                while (n != null) { col++; n = n.proximo; }
            }
        }
        return col;
    }

    public int getTotalItens()    { return totalItens; }
    public int getTamanhoTabela() { return M; }
}
