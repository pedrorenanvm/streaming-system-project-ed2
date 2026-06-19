package listaAutoajustavel;

public class No<T> {

    public T     chave;
    public int   frequencia;
    public No<T> proximo;
    public No<T> anterior;

    public No(T chave) {
        this.chave      = chave;
        this.frequencia = 0;
        this.proximo    = null;
        this.anterior   = null;
    }
}
