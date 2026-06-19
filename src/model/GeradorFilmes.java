package model;

import java.util.ArrayList;
import java.util.List;

public class GeradorFilmes {

    public static final String[] CATEGORIAS = {
        "Ação", "Comédia", "Drama", "Terror", "Ficção Científica",
        "Animação", "Romance", "Documentário", "Suspense", "Aventura"
    };

    private static final String[][] PREFIXOS = {
        {"Operação", "Missão", "Força", "Combate", "Guerra"},
        {"Minha",    "A Vida", "O Dia", "Família", "Confusão"},
        {"A Última", "O Amor", "Memórias", "Saudade", "Destino"},
        {"A Maldição","O Fantasma","Noite",  "Sombra", "Pavor"},
        {"Galáxia",  "Futuro", "Robô",    "Planeta", "Universo"},
        {"O Pequeno","A Grande","Mundo de","Aventura de","Reino"},
        {"Amor em",  "Corações","Paixão", "Eternamente","Sempre"},
        {"A Verdade","Segredos de","Por Dentro","Revelando","O Mundo"},
        {"Sem Saída","O Suspeito","Armadilha","Rastros","Enigma"},
        {"Em Busca", "A Jornada","O Tesouro","Expedição","Além"}
    };

    private static final String[][] SUFIXOS = {
        {"das Sombras","Final","Suprema","Total","sem Limites"},
        {"Impossível","em Família","Perfeito","ao Contrário","de Todo Dia"},
        {"de Uma Vida","Perdido","Encontrado","Esquecido","do Passado"},
        {"do Subúrbio","Eterno","Sem Nome","da Escuridão","Interior"},
        {"Distante","em Colapso","Paralelo","Proibido","Esquecido"},
        {"Leo","Nina","Max","Pip","Zara"},
        {"Paris","Lisboa","Roma","Tóquio","Buenos Aires"},
        {"Amazônia","Oceanos","IA","Espaço","Cidades"},
        {"Perfeito","em Jogo","Oculto","Duplo","Final"},
        {"do Eldorado","Perdida","da Esperança","Desconhecida","do Fim"}
    };

    private static final String[] SINOPSES = {
        "Uma história emocionante que prende o espectador do início ao fim.",
        "Personagens marcantes enfrentam desafios impossíveis com muito humor.",
        "Uma jornada de autodescoberta que questiona valores mais profundos.",
        "O suspense cresce a cada cena nessa produção aterrorizante.",
        "Uma obra que redefine o cinema com sua narrativa não-linear futurista.",
        "Animação premiada que encanta crianças e adultos ao redor do mundo.",
        "A amizade e o amor se entrelaçam nessa produção romântica internacional.",
        "Baseado em fatos reais, expõe verdades que muitos preferem ignorar.",
        "Cada reviravolte surpreende o espectador nesse thriller psicológico.",
        "Uma aventura épica repleta de descobertas em terras desconhecidas."
    };

    public static List<Filme> gerarFilmes(int quantidade) {
        List<Filme> filmes = new ArrayList<>();
        int catLen = CATEGORIAS.length;

        for (int i = 1; i <= quantidade; i++) {
            int catIdx = (i - 1) % catLen;
            int varIdx = ((i - 1) / catLen) % 5;

            String nome = PREFIXOS[catIdx][varIdx] + " " + SUFIXOS[catIdx][varIdx];
            if (i > catLen * 5) {
                nome = nome + " " + ((i / (catLen * 5)) + 1);
            }

            int    ano       = 1990 + (i % 35);
            String sinopse   = SINOPSES[catIdx];
            String categoria = CATEGORIAS[catIdx];

            filmes.add(new Filme(i, nome, sinopse, ano, categoria));
        }
        return filmes;
    }
}
