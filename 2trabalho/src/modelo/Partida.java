package modelo;

import modelo.Enums.Dificuldade;
import modelo.Jogador.*;
import java.io.Serializable;

// Requisito técnico: Classe Partida gerenciando os turnos, modos de jogo e duração da partida
public class Partida implements Serializable {
    private Jogador jogador1;
    private Jogador jogador2;
    private long tempoInicio;
    private long duracaoSegundos;
    private boolean turnoJogador1 = true;

    // Modo Humano vs Computador
    public Partida(String nomeJogador1, Dificuldade dificuldade) {
        this.jogador1 = new JogadorHumano(nomeJogador1);
        this.jogador2 = new JogadorComputador(dificuldade);
        this.tempoInicio = System.currentTimeMillis();
    }

    // Modo Humano vs Humano
    public Partida(String nomeJogador1, String nomeJogador2) {
        this.jogador1 = new JogadorHumano(nomeJogador1);
        this.jogador2 = new JogadorHumano(nomeJogador2);
        this.tempoInicio = System.currentTimeMillis();
    }

    public Jogador getJogador1() { return jogador1; }
    public Jogador getJogador2() { return jogador2; }
    public boolean isContraComputador() { return jogador2 instanceof JogadorComputador; }

    public boolean isTurnoJogador1() { return turnoJogador1; }
    public void alternarTurno() { turnoJogador1 = !turnoJogador1; }

    public Jogador getJogadorAtual() { return turnoJogador1 ? jogador1 : jogador2; }
    public Jogador getOponenteAtual() { return turnoJogador1 ? jogador2 : jogador1; }

   
    public boolean isPartidaFinalizada() {
        return jogador1.atingiuLimiteAgua() || jogador2.atingiuLimiteAgua();
    }

    // RF06: Cálculo da duração total da partida
    public void finalizarTempo() {
        this.duracaoSegundos = (System.currentTimeMillis() - tempoInicio) / 1000;
    }
    public long getDuracaoSegundos() { return duracaoSegundos; }
}