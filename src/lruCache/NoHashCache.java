package lruCache;

import listaAutoajustavel.No;


public class NoHashCache {

    public int           chave;
    public No<ItemCache> refLista;
    public NoHashCache   proximo;

    public NoHashCache(int chave, No<ItemCache> refLista) {
        this.chave    = chave;
        this.refLista = refLista;
        this.proximo  = null;
    }
}
