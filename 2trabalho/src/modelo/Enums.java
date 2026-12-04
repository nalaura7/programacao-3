package modelo;

import java.io.Serializable;

// Requisito técnico: Uso de enumerações (enum) para estados da célula, orientação, resultado do tiro e dificuldade
public class Enums implements Serializable {
    public enum EstadoCelula { AGUA, NAVIO, TIRO_AGUA, TIRO_ACERTO }
    public enum Orientacao { HORIZONTAL, VERTICAL }
    public enum ResultadoTiro { AGUA, ACERTO, AFUNDOU }
    public enum Dificuldade { FACIL, DIFICIL }
}
