package cliente;

import comunicacao.CamadaComunicacao;
import listaAutoajustavel.No;
import lruCache.CacheCliente;
import lruCache.ItemCache;
import model.Filme;
import model.GeradorFilmes;
import servidor.Servidor;
import splayTree.ArvoreSplay;
import splayTree.NoSplay;

import java.util.List;

public class Cliente {

    private final String nome;

    private final CacheCliente cache;
    private final ArvoreSplay  splayPreferencias;

    private final Servidor servidor;

    private int totalHits;
    private int totalMisses;

    private static final int LIMITE_CACHE = 50;

    public Cliente(String nome, Servidor servidor) {
        this.nome              = nome;
        this.servidor          = servidor;
        this.cache             = new CacheCliente(LIMITE_CACHE);
        this.splayPreferencias = new ArvoreSplay();
    }

    public void preAquecer(int[] ids) {
        for (int id : ids) {
            if (cache.contem(id)) continue;
            Servidor.ResultadoBusca r = servidor.buscarComIndice(id, nome);
            if (r.filme != null) {
                cache.put(id, r.filme.getNome());
            }
        }
        cache.getLogRemovidos().clear();
    }

    public ResultadoConsulta buscar(String nomeFilme, boolean usarIndice) {

        int id = servidor.resolverId(nomeFilme);
        if (id == -1) {
            return ResultadoConsulta.invalido(nomeFilme);
        }

        int[] compCache = new int[1];
        No<ItemCache> noCache = cache.get(id, compCache);

        if (noCache != null) {
            totalHits++;
            int catIdx = (id - 1) % 10;
            splayPreferencias.registrarAcesso(catIdx, GeradorFilmes.CATEGORIAS[catIdx]);
            String rec = gerarRecomendacao();
            return ResultadoConsulta.hit(nomeFilme, id, noCache.chave.nome, compCache[0], rec);
        }

        totalMisses++;
        Servidor.ResultadoBusca resSrv = usarIndice
            ? servidor.buscarComIndice(id, nome)
            : servidor.buscarSemIndice(id, nome);

        if (resSrv.filme == null) {
            return ResultadoConsulta.invalido(nomeFilme);
        }

        boolean evictou = cache.put(id, resSrv.filme.getNome());

        int catIdx = resSrv.filme.getIndiceCategoria();
        splayPreferencias.registrarAcesso(catIdx, GeradorFilmes.CATEGORIAS[catIdx]);

        String rec = gerarRecomendacao();

        return ResultadoConsulta.miss(nomeFilme, resSrv.filme, resSrv.comparacoes,
                                     usarIndice, evictou, rec);
    }

    private String gerarRecomendacao() {
        NoSplay raiz = splayPreferencias.getRaiz();
        if (raiz == null) return "";
        List<Filme> sugestoes = servidor.recomendar(raiz.chave);
        if (sugestoes.isEmpty()) return "";
        for (Filme f : sugestoes) {
            if (!cache.contem(f.getId())) {
                return "RECOMENDACAO:" + f.getId() + "|" + f.getNome();
            }
        }
        return "RECOMENDACAO:" + sugestoes.get(0).getId() + "|" + sugestoes.get(0).getNome();
    }

    public List<No<ItemCache>> getTop10Recentes()    { return cache.getTopRecentes(10); }
    public List<String>  getLogRemovidos()    { return cache.getLogRemovidos(); }
    public List<NoSplay> getTop5Preferencias(){ return splayPreferencias.getTopNFrequencia(5); }
    public NoSplay       getCategoriaFavorita(){ return splayPreferencias.getRaiz(); }

    public String getNome()        { return nome; }
    public int    getTotalHits()   { return totalHits; }
    public int    getTotalMisses() { return totalMisses; }
    public int    getTamanhoCache(){ return cache.getTamanho(); }
    public int    getColisoesCache(){ return cache.getColisoes(); }

    public static class ResultadoConsulta {
        public final String  nomeBuscado;
        public final int     idResolvido;
        public final Filme   filme;
        public final boolean cacheHit;
        public final boolean invalido;
        public final int     comparacoesCache;
        public final int     comparacoesServidor;
        public final boolean usouIndice;
        public final boolean evictou;
        public final String  recomendacao;

        private ResultadoConsulta(String nomeBuscado, int id, Filme filme,
                                  boolean hit, boolean invalido,
                                  int compCache, int compServidor, boolean usouIndice,
                                  boolean evictou, String rec) {
            this.nomeBuscado          = nomeBuscado;
            this.idResolvido          = id;
            this.filme                = filme;
            this.cacheHit             = hit;
            this.invalido             = invalido;
            this.comparacoesCache     = compCache;
            this.comparacoesServidor  = compServidor;
            this.usouIndice           = usouIndice;
            this.evictou              = evictou;
            this.recomendacao         = rec;
        }

        static ResultadoConsulta invalido(String nome) {
            return new ResultadoConsulta(nome, -1, null, false, true, 0, 0, false, false, "");
        }

        static ResultadoConsulta hit(String nome, int id, String nomeFilme, int compCache, String rec) {
            Filme f = new Filme(id, nomeFilme, "", 0, "");
            return new ResultadoConsulta(nome, id, f, true, false, compCache, 0, false, false, rec);
        }

        static ResultadoConsulta miss(String nome, Filme filme, int compServidor,
                                      boolean usouIndice, boolean evictou, String rec) {
            return new ResultadoConsulta(nome, filme.getId(), filme, false, false,
                                         0, compServidor, usouIndice, evictou, rec);
        }
    }
}
