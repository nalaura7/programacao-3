package modelo;

import java.io.*;
import java.nio.file.*;
import java.util.*;

// Persistência em arquivo para Ranking (RF07) e Salvar/Retomar Partida (RF08)
public class GerenciadorArquivos {
    private static final String ARQ_SAVE = "partida_salva.dat";
    private static final String ARQ_RANKING = "ranking.txt";

    // RF08: Serialização do estado da partida em arquivo
    public static void salvarPartida(Partida partida) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(ARQ_SAVE))) {
            out.writeObject(partida);
        }
    }

    // RF08: Recuperação de partida salva em andamento
    public static Partida carregarPartida() throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(ARQ_SAVE))) {
            return (Partida) in.readObject();
        }
    }

    // RF07: Persistência dos resultados no arquivo de ranking
    public static void salvarRanking(String nome, int tiros, double precisao, long tempo) {
        String linha = String.format("%s - Tiros: %d | Precisão: %.1f%% | Tempo: %ds%n", nome, tiros, precisao, tempo);
        try {
            Files.write(Paths.get(ARQ_RANKING), linha.getBytes(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) { e.printStackTrace(); }
    }

    // RF07: Leitura e ordenação dos melhores resultados (menor quantidade de tiros)
    public static String lerRanking() {
        try {
            if (!Files.exists(Paths.get(ARQ_RANKING))) return "Nenhum registro ainda.";
            List<String> linhas = Files.readAllLines(Paths.get(ARQ_RANKING));
            linhas.sort(Comparator.comparingInt(l -> {
                try { return Integer.parseInt(l.split("Tiros: ")[1].split(" ")[0]); }
                catch (Exception e) { return 999; }
            }));
            return String.join("\n", linhas);
        } catch (IOException e) { return "Erro ao ler ranking."; }
    }
}
