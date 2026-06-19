package lruCache;

import listaAutoajustavel.ListaAutoajustavel;
import listaAutoajustavel.No;

import java.util.ArrayList;
import java.util.List;

public class CacheCliente {

    private final int                           capacidade;
    private final TabelaHashCache               indice;
    private final ListaAutoajustavel<ItemCache> lista;
    private final List<String>                  logRemovidos;


    private static final int TAMANHO_HASH = 53;

    public CacheCliente(int capacidade) {
        this.capacidade   = capacidade;
        this.indice       = new TabelaHashCache(TAMANHO_HASH);
        this.lista        = new ListaAutoajustavel<>();
        this.logRemovidos = new ArrayList<>();
    }

    public No<ItemCache> get(int filmId, int[] comparacoes) {
        No<ItemCache> ref = indice.buscarComIndice(filmId, comparacoes);
        if (ref == null) return null;
        lista.moverParaFrente(ref);
        return ref;
    }

    public boolean contem(int filmId) {
        int[] descarte = new int[1];
        return indice.buscarComIndice(filmId, descarte) != null;
    }


    public boolean put(int filmId, String nome) {
        boolean evictou = false;

        if (lista.tamanho() >= capacidade) {
            No<ItemCache> removido = lista.removerUltimo();
            if (removido != null) {
                indice.remover(removido.chave.filmId);
                logRemovidos.add("[ID:" + removido.chave.filmId + "] " + removido.chave.nome);
                evictou = true;
            }
        }

        No<ItemCache> novo = lista.inserirNoInicio(new ItemCache(filmId, nome));
        indice.inserir(filmId, novo);
        return evictou;
    }

    public List<No<ItemCache>> getTopRecentes(int n) { return lista.getTopN(n); }
    public List<String>        getLogRemovidos()      { return logRemovidos; }
    public int  getTamanho()     { return lista.tamanho(); }
    public int  getCapacidade()  { return capacidade; }
    public int  getColisoes()    { return indice.contarColisoes(); }
    public int  getTamanhoHash() { return indice.getTamanhoTabela(); }
}
