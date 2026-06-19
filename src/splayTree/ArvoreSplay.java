package splayTree;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ArvoreSplay {

    public NoSplay raiz;

    private NoSplay rds(NoSplay x) {
        NoSplay y = x.esq;
        x.esq = y.dir;
        y.dir = x;
        return y;
    }

    private NoSplay res(NoSplay x) {
        NoSplay y = x.dir;
        x.dir = y.esq;
        y.esq = x;
        return y;
    }

    private NoSplay difusao(NoSplay r, int k) {
        if (r == null || r.chave == k) return r;

        if (r.chave > k) {
            if (r.esq == null) return r;
            if (r.esq.chave > k) {
                r.esq.esq = difusao(r.esq.esq, k);
                r = rds(r);
            } else if (r.esq.chave < k) {
                r.esq.dir = difusao(r.esq.dir, k);
                if (r.esq.dir != null) r.esq = res(r.esq);
            }
            return (r.esq == null) ? r : rds(r);
        } else {
            if (r.dir == null) return r;
            if (r.dir.chave > k) {
                r.dir.esq = difusao(r.dir.esq, k);
                if (r.dir.esq != null) r.dir = rds(r.dir);
            } else if (r.dir.chave < k) {
                r.dir.dir = difusao(r.dir.dir, k);
                r = res(r);
            }
            return (r.dir == null) ? r : res(r);
        }
    }

    public void registrarAcesso(int chave, String rotulo) {
        if (raiz == null) {
            raiz = new NoSplay(chave, rotulo);
            return;
        }

        raiz = difusao(raiz, chave);

        if (raiz.chave == chave) {
            raiz.contadorAcessos++;
            return;
        }

        NoSplay novo = new NoSplay(chave, rotulo);
        if (raiz.chave > chave) {
            novo.dir  = raiz;
            novo.esq  = raiz.esq;
            raiz.esq  = null;
        } else {
            novo.esq  = raiz;
            novo.dir  = raiz.dir;
            raiz.dir  = null;
        }
        raiz = novo;
    }

    public boolean buscar(int chave) {
        if (raiz == null) return false;
        raiz = difusao(raiz, chave);
        return raiz.chave == chave;
    }

    public NoSplay getRaiz() { return raiz; }

    public List<NoSplay> getTopNFrequencia(int n) {
        List<NoSplay> todos = new ArrayList<>();
        coletarTodos(raiz, todos);
        todos.sort(Comparator.comparingInt((NoSplay no) -> no.contadorAcessos).reversed());
        return todos.subList(0, Math.min(n, todos.size()));
    }

    public List<NoSplay> getTopNProximidade(int n) {
        List<NoSplay> resultado = new ArrayList<>();
        preOrdemLimitado(raiz, n, resultado);
        return resultado;
    }

    private void preOrdemLimitado(NoSplay r, int n, List<NoSplay> acc) {
        if (r == null || acc.size() >= n) return;
        acc.add(r);
        preOrdemLimitado(r.esq, n, acc);
        preOrdemLimitado(r.dir, n, acc);
    }

    private void coletarTodos(NoSplay r, List<NoSplay> lista) {
        if (r == null) return;
        lista.add(r);
        coletarTodos(r.esq, lista);
        coletarTodos(r.dir, lista);
    }

    public int tamanho() {
        return contarNos(raiz);
    }

    private int contarNos(NoSplay r) {
        if (r == null) return 0;
        return 1 + contarNos(r.esq) + contarNos(r.dir);
    }
}
