package modelo;

import modelo.Enums.EstadoCelula;
import java.io.Serializable;

// Requisito técnico: Classe Celula representando cada posição individual da grade 10x10
public class Celula implements Serializable {
    private EstadoCelula estado = EstadoCelula.AGUA;
    private Navio navio;

    public EstadoCelula getEstado() { return estado; }
    public void setEstado(EstadoCelula estado) { this.estado = estado; }
    public Navio getNavio() { return navio; }
    public void setNavio(Navio navio) {
        this.navio = navio;
        this.estado = EstadoCelula.NAVIO;
    }
}
