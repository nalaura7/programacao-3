package modelo;

import modelo.Enums.Dificuldade;
import modelo.Enums.EstadoCelula;
import java.io.Serializable;
import java.util.*;

// Requisito técnico: Classe abstrata Jogador com implementações JogadorHumano e JogadorComputador
public abstract class Jogador implements Serializable {
    public static final int LIMITE_AGUA = 7;

    protected String nome;
    protected Tabuleiro tabuleiro = new Tabuleiro();
    protected int tirosDisparados = 0;
    protected int tirosAcertados = 0;

    public Jogador(String nome) { this.nome = nome; }
    public Tabuleiro getTabuleiro() { return tabuleiro; }
    public String getNome() { return nome; }

    // RF06: Contabilização de estatísticas (tiros, acertos e precisão)
    public void registrarTiro(boolean acertou) {
        tirosDisparados++;
        if (acertou) tirosAcertados++;
    }
    public int getTirosDisparados() { return tirosDisparados; }
    public int getTirosAcertados() { return tirosAcertados; }

    public double getPrecisao() {
        return tirosDisparados == 0 ? 0 : (tirosAcertados * 100.0) / tirosDisparados;
    }

    // Tiros na água = disparados - acertados
    public int getTirosAgua() { return tirosDisparados - tirosAcertados; }

    public boolean atingiuLimiteAgua() { return getTirosAgua() >= LIMITE_AGUA; }

    // RF03: Frota mínima (1 porta-aviões, 1 encouraçado, 2 cruzadores e 2 submarinos)
    public static List<Navio> criarFrotaPadrao() {
        return Arrays.asList(
            new Navio.PortaAvioes(),
            new Navio.Encouracado(),
            new Navio.Cruzador(), new Navio.Cruzador(),
            new Navio.Submarino(), new Navio.Submarino()
        );
    }

    public static class JogadorHumano extends Jogador {
        public JogadorHumano(String nome) { super(nome); }
    }

    public static class JogadorComputador extends Jogador {
        private Dificuldade dificuldade;
        private Queue<Posicao> alvosPrioritarios = new LinkedList<>();
        private Random rand = new Random();

        public JogadorComputador(Dificuldade dificuldade) {
            super("Computador (" + dificuldade + ")");
            this.dificuldade = dificuldade;
            this.tabuleiro.posicionarFrotaAleatoria(criarFrotaPadrao());
        }

        // RF05: Dois níveis de dificuldade (aleatório no fácil; busca ao redor de acertos no difícil)
        public Posicao escolherAlvo(Tabuleiro tabInimigo) {
            if (dificuldade == Dificuldade.DIFICIL) {
                while (!alvosPrioritarios.isEmpty()) {
                    Posicao p = alvosPrioritarios.poll();
                    if (isValidoParaTiro(tabInimigo, p.linha, p.coluna)) return p;
                }
            }
            while (true) {
                int l = rand.nextInt(Tabuleiro.TAMANHO);
                int c = rand.nextInt(Tabuleiro.TAMANHO);
                if (isValidoParaTiro(tabInimigo, l, c)) return new Posicao(l, c);
            }
        }

        // RF05: Enfileira posições adjacentes (norte, sul, leste, oeste) após um acerto no modo difícil
        public void notificarAcerto(Posicao p, Tabuleiro tabInimigo) {
            if (dificuldade == Dificuldade.DIFICIL) {
                int[][] dirs = {{-1,0}, {1,0}, {0,-1}, {0,1}};
                for (int[] d : dirs) {
                    int nl = p.linha + d[0], nc = p.coluna + d[1];
                    if (isValidoParaTiro(tabInimigo, nl, nc)) {
                        alvosPrioritarios.add(new Posicao(nl, nc));
                    }
                }
            }
        }

        private boolean isValidoParaTiro(Tabuleiro t, int l, int c) {
            if (l < 0 || l >= Tabuleiro.TAMANHO || c < 0 || c >= Tabuleiro.TAMANHO) return false;
            EstadoCelula e = t.getCelula(l, c).getEstado();
            return e != EstadoCelula.TIRO_AGUA && e != EstadoCelula.TIRO_ACERTO;
        }
    }
}