package servidor;

import HashTable.TabelaHash;
import LinkedList.ListaLigada;
import comunicacao.CamadaComunicacao;
import model.Filme;
import model.GeradorFilmes;
import splayTree.ArvoreSplay;
import splayTree.NoSplay;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Servidor {
    private final ListaLigada      armazenamento;
    private final TabelaHash       indiceHash;
    private final ArvoreSplay      splayPopularidade;
    private final Map<String, Integer> nomeParaId;
    private       CamadaComunicacao camadaCom;

    private static final int TAMANHO_HASH = 1009;

    public Servidor() {
        this.armazenamento     = new ListaLigada();
        this.indiceHash        = new TabelaHash(TAMANHO_HASH);
        this.splayPopularidade = new ArvoreSplay();
        this.nomeParaId        = new HashMap<>();
        this.camadaCom         = new CamadaComunicacao();
    }

    public void inicializar() {
        List<Filme> filmes = GeradorFilmes.gerarFilmes(1000);
        for (Filme f : filmes) {
            ListaLigada.No ref = armazenamento.inserir(f);
            indiceHash.inserir(f.getId(), ref);
            nomeParaId.put(f.getNome().toLowerCase(), f.getId());
        }
    }

    public int resolverId(String nome) {
        Integer id = nomeParaId.get(nome.toLowerCase());
        return (id != null) ? id : -1;
    }

    public ResultadoBusca buscarComIndice(int id, String nomeCliente) {
        int[] comp = {0};
        Filme f = indiceHash.buscarComIndice(id, comp);

        if (f != null) {
            splayPopularidade.registrarAcesso(id, f.getNome());
            String msgResposta = f.toMensagemProtocolo();
            String msgReq      = CamadaComunicacao.msgGet(id);
            camadaCom.transmitir(msgReq,      false);
            camadaCom.transmitir(msgResposta, false);
        }
        return new ResultadoBusca(f, comp[0], true);
    }

    public ResultadoBusca buscarSemIndice(int id, String nomeCliente) {
        int[] comp = {0};
        Filme f = armazenamento.buscarSemIndice(id, comp);

        if (f != null) {
            splayPopularidade.registrarAcesso(id, f.getNome());
            String msgResposta = f.toMensagemProtocolo();
            camadaCom.transmitir(CamadaComunicacao.msgGet(id), false);
            camadaCom.transmitir(msgResposta, false);
        }
        return new ResultadoBusca(f, comp[0], false);
    }

    public void processarLogin(String usuario) {
        String req  = CamadaComunicacao.msgLogin(usuario);
        String resp = CamadaComunicacao.msgLoginOk();
        camadaCom.transmitir(req,  false);
        camadaCom.transmitir(resp, false);
    }

    public List<Filme> recomendar(int catIdx) {
        return listarPorCategoria(GeradorFilmes.CATEGORIAS[catIdx % 10]);
    }

    public List<Filme> amostraCatalogo(int n) {
        List<Filme> amostra = new ArrayList<>();
        ListaLigada.No atual = armazenamento.getCabeca();
        int c = 0;
        while (atual != null && c < n) {
            amostra.add(atual.filme);
            atual = atual.proximo;
            c++;
        }
        return amostra;
    }

    public List<Filme> listarPorCategoria(String categoria) {
        List<Filme> resultado = new ArrayList<>();
        ListaLigada.No atual = armazenamento.getCabeca();
        while (atual != null) {
            if (atual.filme.getCategoria().equalsIgnoreCase(categoria))
                resultado.add(atual.filme);
            atual = atual.proximo;
        }
        return resultado;
    }

    public NoSplay getFilmeMaisPopular() {
        return splayPopularidade.getRaiz();
    }

    public List<NoSplay> getTop10Populares() {
        return splayPopularidade.getTopNProximidade(10);
    }

    public List<NoSplay> getTop10Frequentes() {
        return splayPopularidade.getTopNFrequencia(10);
    }

    public int getTotalFilmes()      { return armazenamento.getTamanho(); }
    public int getColisoes()         { return indiceHash.contarColisoes(); }
    public int getTamanhoHash()      { return indiceHash.getTamanhoTabela(); }
    public CamadaComunicacao getCamadaCom() { return camadaCom; }

    public static class ResultadoBusca {
        public final Filme   filme;
        public final int     comparacoes;
        public final boolean usouIndice;

        public ResultadoBusca(Filme filme, int comparacoes, boolean usouIndice) {
            this.filme       = filme;
            this.comparacoes = comparacoes;
            this.usouIndice  = usouIndice;
        }
    }
}
