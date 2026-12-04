package modelo;

import modelo.Enums.*;
import modelo.Excecoes.*;
import java.io.Serializable;
import java.util.*;

// Requisito técnico: Classe Tabuleiro isolando a lógica do domínio (10x10) da camada visual
public class Tabuleiro implements Serializable {
    public static final int TAMANHO = 10;
    private Celula[][] grade = new Celula[TAMANHO][TAMANHO];
    private List<Navio> navios = new ArrayList<>();

    public Tabuleiro() {
        for (int i = 0; i < TAMANHO; i++) {
            for (int j = 0; j < TAMANHO; j++) {
                grade[i][j] = new Celula();
            }
        }
    }

    public Celula getCelula(int l, int c) { return grade[l][c]; }
    public List<Navio> getNavios() { return navios; }

    // RF02: Validação de limites do tabuleiro e sobreposição de navios
    public void posicionarNavio(Navio navio, Posicao inicio, Orientacao orientacao) throws PosicaoInvalidaException {
        int l = inicio.linha;
        int c = inicio.coluna;

        if (orientacao == Orientacao.HORIZONTAL && c + navio.getTamanho() > TAMANHO)
            throw new PosicaoInvalidaException("Navio ultrapassa a borda direita.");
        if (orientacao == Orientacao.VERTICAL && l + navio.getTamanho() > TAMANHO)
            throw new PosicaoInvalidaException("Navio ultrapassa a borda inferior.");

        for (int i = 0; i < navio.getTamanho(); i++) {
            int rl = (orientacao == Orientacao.VERTICAL) ? l + i : l;
            int rc = (orientacao == Orientacao.HORIZONTAL) ? c + i : c;
            if (grade[rl][rc].getNavio() != null)
                throw new PosicaoInvalidaException("Já existe um navio nesta posição.");
        }

        for (int i = 0; i < navio.getTamanho(); i++) {
            int rl = (orientacao == Orientacao.VERTICAL) ? l + i : l;
            int rc = (orientacao == Orientacao.HORIZONTAL) ? c + i : c;
            grade[rl][rc].setNavio(navio);
        }
        navios.add(navio);
    }

    // RF02: Posicionamento automático aleatório da frota
    public void posicionarFrotaAleatoria(List<Navio> frota) {
        Random rand = new Random();
        for (Navio navio : frota) {
            boolean colocado = false;
            while (!colocado) {
                try {
                    int l = rand.nextInt(TAMANHO);
                    int c = rand.nextInt(TAMANHO);
                    Orientacao o = rand.nextBoolean() ? Orientacao.HORIZONTAL : Orientacao.VERTICAL;
                    posicionarNavio(navio, new Posicao(l, c), o);
                    colocado = true;
                } catch (PosicaoInvalidaException ignored) {}
            }
        }
    }

    // RF04: Processamento de tiro retornando água, acerto ou navio afundado
    public ResultadoTiro receberTiro(Posicao p) throws TiroRepetidoException {
        Celula cel = grade[p.linha][p.coluna];
        if (cel.getEstado() == EstadoCelula.TIRO_AGUA || cel.getEstado() == EstadoCelula.TIRO_ACERTO) {
            throw new TiroRepetidoException("Você já atirou nesta célula!");
        }

        if (cel.getNavio() != null) {
            cel.setEstado(EstadoCelula.TIRO_ACERTO);
            cel.getNavio().registrarAcerto();
            return cel.getNavio().estaAfundado() ? ResultadoTiro.AFUNDOU : ResultadoTiro.ACERTO;
        } else {
            cel.setEstado(EstadoCelula.TIRO_AGUA);
            return ResultadoTiro.AGUA;
        }
    }

    // RF06: Verifica condição de vitória (todos os navios afundados)
    public boolean todosAfundados() {
        return !navios.isEmpty() && navios.stream().allMatch(Navio::estaAfundado);
    }
}
