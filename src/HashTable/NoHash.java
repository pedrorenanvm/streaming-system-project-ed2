package HashTable;

import LinkedList.ListaLigada;
import model.Filme;

public class NoHash {
    public int              chave;
    public ListaLigada.No   refListaLigada;
    public NoHash           proximo;

    public NoHash(int chave, ListaLigada.No ref) {
        this.chave          = chave;
        this.refListaLigada = ref;
        this.proximo        = null;
    }
}
