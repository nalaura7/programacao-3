package modelo;

// Requisito técnico: Exceções personalizadas para validação de regras do jogo
public class Excecoes {
    public static class PosicaoInvalidaException extends Exception {
        public PosicaoInvalidaException(String msg) { super(msg); }
    }

    public static class TiroRepetidoException extends Exception {
        public TiroRepetidoException(String msg) { super(msg); }
    }
}
