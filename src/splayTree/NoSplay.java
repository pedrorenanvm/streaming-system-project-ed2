package splayTree;

public class NoSplay {

    public int    chave;
    public String rotulo;
    public int    contadorAcessos;
    public NoSplay esq, dir;

    public NoSplay(int chave, String rotulo) {
        this.chave           = chave;
        this.rotulo          = rotulo;
        this.contadorAcessos = 1;
        this.esq             = null;
        this.dir             = null;
    }
}
