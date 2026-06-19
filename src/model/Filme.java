package model;

public class Filme {

    private int    id;
    private String nome;
    private String sinopse;
    private int    ano;
    private String categoria;

    public Filme(int id, String nome, String sinopse, int ano, String categoria) {
        this.id        = id;
        this.nome      = nome;
        this.sinopse   = sinopse;
        this.ano       = ano;
        this.categoria = categoria;
    }

    public int    getId()        { return id; }
    public String getNome()      { return nome; }
    public String getSinopse()   { return sinopse; }
    public int    getAno()       { return ano; }
    public String getCategoria() { return categoria; }

    public int getIndiceCategoria() {
        return (id - 1) % 10;
    }

    @Override
    public String toString() {
        return String.format("[%04d] %-40s (%d) | %s", id, nome, ano, categoria);
    }

    public String toStringDetalhado() {
        return String.format(
            "  ID       : %d\n  Título   : %s\n  Ano      : %d\n" +
            "  Categoria: %s\n  Sinopse  : %s",
            id, nome, ano, categoria, sinopse);
    }

    public String toMensagemProtocolo() {
        return "FILME:" + id + "|" + nome + "|" + ano + "|" + categoria + "|" + sinopse;
    }
}
