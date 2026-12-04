package modelo;

import java.io.Serializable;
import java.util.Objects;

// Requisito técnico: Classe Posicao para encapsular coordenadas (linha e coluna) no tabuleiro
public class Posicao implements Serializable {
    public final int linha;
    public final int coluna;

    public Posicao(int linha, int coluna) {
        this.linha = linha;
        this.coluna = coluna;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Posicao)) return false;
        Posicao p = (Posicao) o;
        return linha == p.linha && coluna == p.coluna;
    }

    @Override
    public int hashCode() { return Objects.hash(linha, coluna); }
}
