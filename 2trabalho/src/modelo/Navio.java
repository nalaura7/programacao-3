package modelo;

import java.io.Serializable;

// Requisito técnico: Classe abstrata Navio com subclasses e comportamento polimórfico
public abstract class Navio implements Serializable {
    protected String nome;
    protected int tamanho;
    protected int acertos = 0;

    public Navio(String nome, int tamanho) {
        this.nome = nome;
        this.tamanho = tamanho;
    }

    public void registrarAcerto() { acertos++; }
    public boolean estaAfundado() { return acertos >= tamanho; }
    public String getNome() { return nome; }
    public int getTamanho() { return tamanho; }

    // Método abstrato polimórfico implementado por cada tipo de embarcação
    public abstract String getMensagemAfundado();

    // Subclasses da frota mínima exigida (RF03)
    public static class PortaAvioes extends Navio {
        public PortaAvioes() { super("Porta-Aviões", 5); }
        @Override public String getMensagemAfundado() { return "O gigante Porta-Aviões foi para o fundo do mar!"; }
    }

    public static class Encouracado extends Navio {
        public Encouracado() { super("Encouraçado", 4); }
        @Override public String getMensagemAfundado() { return "Encouraçado destruído com sucesso!"; }
    }

    public static class Cruzador extends Navio {
        public Cruzador() { super("Cruzador", 3); }
        @Override public String getMensagemAfundado() { return "Cruzador neutralizado!"; }
    }

    public static class Submarino extends Navio {
        public Submarino() { super("Submarino", 2); }
        @Override public String getMensagemAfundado() { return "Submarino detectado e afundado!"; }
    }
}
