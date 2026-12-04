package visao;

import modelo.*;
import modelo.Enums.*;
import modelo.Excecoes.*;
import modelo.Jogador.JogadorComputador;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class BatalhaNavalGUI extends JFrame {
    private CardLayout cards = new CardLayout();
    private JPanel painelPrincipal = new JPanel(cards);

    private Partida partida;

    // --- CORES DO TEMA ---
    private static Color MARINHO_FUNDO = new Color(11, 25, 44);
    private static Color MARINHO_PAINEL = new Color(19, 42, 74);
    private static Color MARINHO_MEDIO = new Color(30, 62, 106);
    private static Color MARINHO_HOVER = new Color(43, 84, 140);
    private static Color MARINHO_BORDA = new Color(56, 102, 166);
    private static Color AZUL_PASTEL = new Color(200, 225, 248);
    private static Color AZUL_PASTEL_HOVER = new Color(158, 199, 240);
    private static Color BRANCO = Color.WHITE;
    private static Color COR_ACERTO = new Color(239, 68, 68);
    private static Color COR_LETRA = new Color(252, 165, 165);
    
    private boolean temaClaro = false;

    private CelulaBotao[][] botoesPos = new CelulaBotao[10][10];
    private List<Navio> frotaParaPosicionar;
    private int indiceNavioAtual = 0;
    private int jogadorPosicionando = 1;
    private Orientacao orientacaoAtual = Orientacao.HORIZONTAL;
    private JLabel lblInstrucaoPos = new JLabel();

    private CelulaBotao[][] botoesTab1 = new CelulaBotao[10][10];
    private CelulaBotao[][] botoesTab2 = new CelulaBotao[10][10];
    private JLabel lblTituloTab1 = new JLabel("", SwingConstants.CENTER);
    private JLabel lblTituloTab2 = new JLabel("", SwingConstants.CENTER);
    private JLabel lblStatus = new JLabel("Sua vez de atirar!");

    public BatalhaNavalGUI() {
        setTitle("Batalha Naval - PROG3");
        setSize(1040, 620);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        painelPrincipal.setBackground(MARINHO_FUNDO);
        painelPrincipal.add(criarTelaMenu(), "MENU");
        painelPrincipal.add(criarTelaPosicionamento(), "POSICIONAMENTO");
        painelPrincipal.add(criarTelaBatalha(), "BATALHA");

        add(painelPrincipal);
        cards.show(painelPrincipal, "MENU");
    }

    private JButton criarBotaoMenu(String texto, Color corFundo, Color corHover, Color corTexto, Color corBorda) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("SansSerif", Font.BOLD, 15));
        btn.setForeground(corTexto);
        btn.setBackground(corFundo);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(corBorda, 1));
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(280, 46));

        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(corHover); }
            @Override public void mouseExited(MouseEvent e) { btn.setBackground(corFundo); }
        });
        return btn;
    }

    private class CelulaBotao extends JButton {
        private EstadoCelula estadoVisual = EstadoCelula.AGUA;
        private boolean afundado = false;
        private boolean mostrarNavio = false;
        private boolean hover = false;
        public CelulaBotao(boolean clicavel) {
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(BorderFactory.createLineBorder(MARINHO_FUNDO, 1));
            if (clicavel) setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { if (clicavel) { hover = true; repaint(); } }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        public void atualizarEstado(EstadoCelula estado, boolean mostrarNavio, boolean afundado) {
            this.estadoVisual = estado;
            this.mostrarNavio = mostrarNavio;
            this.afundado = afundado;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            if (estadoVisual == EstadoCelula.NAVIO && mostrarNavio) {
                g2.setColor(MARINHO_MEDIO);
            } else if (estadoVisual == EstadoCelula.TIRO_AGUA) {
                g2.setColor(BRANCO);
            } else if (estadoVisual == EstadoCelula.TIRO_ACERTO) {
                g2.setColor(afundado ? MARINHO_FUNDO : new Color(254, 226, 226));
            } else {
                g2.setColor(hover ? AZUL_PASTEL_HOVER : AZUL_PASTEL);
            }
            g2.fillRect(0, 0, w, h);

            if (estadoVisual == EstadoCelula.NAVIO && mostrarNavio) {
                g2.setColor(AZUL_PASTEL);
                g2.fillRoundRect(5, 5, w - 10, h - 10, 6, 6);
            } else if (estadoVisual == EstadoCelula.TIRO_AGUA) {
                g2.setColor(MARINHO_PAINEL);
                g2.setStroke(new BasicStroke(2f));
                g2.drawArc(w / 4, h / 3, w / 2, h / 3, 0, -180);
            } else if (estadoVisual == EstadoCelula.TIRO_ACERTO) {
                if (afundado) {
                    g2.setColor(COR_ACERTO);
                    g2.setStroke(new BasicStroke(3f));
                    g2.drawLine(7, 7, w - 7, h - 7);
                    g2.drawLine(w - 7, 7, 7, h - 7);
                } else {
                    g2.setColor(COR_ACERTO);
                    g2.fillOval(6, 6, w - 12, h - 12);
                    g2.setColor(BRANCO);
                    g2.fillOval(12, 12, w - 24, h - 24);
                }
            }
            g2.dispose();
        }
    }

    private JPanel montarGradeComCoordenadas(CelulaBotao[][] matriz, int tipoGrade) {
        JPanel grade = new JPanel(new GridLayout(11, 11, 0, 0));
        grade.setBackground(MARINHO_PAINEL);
        grade.setBorder(new EmptyBorder(4, 4, 10, 10));

        for (int r = 0; r < 11; r++) {
            for (int c = 0; c < 11; c++) {
                if (r == 0 && c == 0) {
                    grade.add(new JLabel(""));
                } else if (r == 0) {
                    String letra = String.valueOf((char) ('A' + c - 1));
                    JLabel lbl = new JLabel(letra, SwingConstants.CENTER);
                    lbl.setFont(new Font("SansSerif", Font.BOLD, 15));
                    lbl.setForeground(COR_LETRA);
                    grade.add(lbl);
                } else if (c == 0) {
                    JLabel lbl = new JLabel(String.valueOf(r), SwingConstants.CENTER);
                    lbl.setFont(new Font("SansSerif", Font.BOLD, 15));
                    lbl.setForeground(AZUL_PASTEL);
                    grade.add(lbl);
                } else {
                    final int linha = r - 1;
                    final int coluna = c - 1;
                    boolean clicavel = (tipoGrade == 0 || tipoGrade == 1 || tipoGrade == 2);
                    CelulaBotao btn = new CelulaBotao(clicavel);

                    if (tipoGrade == 0) btn.addActionListener(e -> clicarPosicionar(linha, coluna));
                    else if (tipoGrade == 1) btn.addActionListener(e -> clicarTabuleiro1(linha, coluna));
                    else if (tipoGrade == 2) btn.addActionListener(e -> clicarTabuleiro2(linha, coluna));

                    matriz[linha][coluna] = btn;
                    grade.add(btn);
                }
            }
        }
        return grade;
    }

    private JPanel criarTelaMenu() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(MARINHO_FUNDO);

        JPanel cardCentral = new JPanel();
        cardCentral.setLayout(new BoxLayout(cardCentral, BoxLayout.Y_AXIS));
        cardCentral.setBackground(MARINHO_PAINEL);
        cardCentral.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MARINHO_BORDA, 1),
            new EmptyBorder(42, 65, 42, 65)
        ));

        JLabel titulo = new JLabel("BATALHA NAVAL");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 32));
        titulo.setForeground(BRANCO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel("COMANDO TÁTICO NAVAL");
        subtitulo.setFont(new Font("SansSerif", Font.BOLD, 12));
        subtitulo.setForeground(AZUL_PASTEL);
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnNovo = criarBotaoMenu("Novo Jogo", AZUL_PASTEL, BRANCO, MARINHO_FUNDO, AZUL_PASTEL);
        JButton btnContinuar = criarBotaoMenu("Retomar Partida Salva", MARINHO_MEDIO, MARINHO_HOVER, BRANCO, MARINHO_BORDA);
        JButton btnRanking = criarBotaoMenu("Ranking", MARINHO_MEDIO, MARINHO_HOVER, BRANCO, MARINHO_BORDA);
        JButton btnTema = criarBotaoMenu("Alternar Tema (Claro/Escuro)", MARINHO_MEDIO, MARINHO_HOVER, BRANCO, MARINHO_BORDA);
        JButton btnRegras = criarBotaoMenu("Regras & Sair", MARINHO_MEDIO, MARINHO_HOVER, BRANCO, MARINHO_BORDA);

        btnNovo.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnContinuar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRanking.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnTema.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRegras.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnNovo.addActionListener(e -> iniciarNovoJogo());
        btnContinuar.addActionListener(e -> retomarJogo());
        btnRanking.addActionListener(e -> JOptionPane.showMessageDialog(this, GerenciadorArquivos.lerRanking(), "Ranking (Menos Tiros)", JOptionPane.INFORMATION_MESSAGE));
        btnTema.addActionListener(e -> alternarTema());
        btnRegras.addActionListener(e -> {
            int op = JOptionPane.showOptionDialog(this,
                "Regras:\n1. Posicione seus 6 navios no tabuleiro.\n2. No modo Humano vs Humano, os navios ficam ocultos durante a batalha.\n3. Vence quem afundar toda a frota adversária primeiro.",
                "Regras", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null, new String[]{"Voltar", "Sair do Jogo"}, "Voltar");
            if (op == 1) System.exit(0);
        });

        cardCentral.add(titulo);
        cardCentral.add(Box.createRigidArea(new Dimension(0, 5)));
        cardCentral.add(subtitulo);
        cardCentral.add(Box.createRigidArea(new Dimension(0, 35)));
        cardCentral.add(btnNovo);
        cardCentral.add(Box.createRigidArea(new Dimension(0, 12)));
        cardCentral.add(btnContinuar);
        cardCentral.add(Box.createRigidArea(new Dimension(0, 12)));
        cardCentral.add(btnRanking);
        cardCentral.add(Box.createRigidArea(new Dimension(0, 12)));
        cardCentral.add(btnTema);
        cardCentral.add(Box.createRigidArea(new Dimension(0, 12)));
        cardCentral.add(btnRegras);

        p.add(cardCentral);
        return p;
    }

    private void alternarTema() {
        temaClaro = !temaClaro;
        if (temaClaro) {
            MARINHO_FUNDO = new Color(230, 230, 235); 
            MARINHO_PAINEL = new Color(200, 205, 210);
            MARINHO_MEDIO = new Color(150, 160, 170);
            MARINHO_HOVER = new Color(180, 185, 190);
            MARINHO_BORDA = new Color(100, 100, 100);
            AZUL_PASTEL = new Color(80, 120, 180);
            BRANCO = Color.BLACK;
            COR_LETRA = Color.DARK_GRAY;
        } else {
            MARINHO_FUNDO = new Color(11, 25, 44); 
            MARINHO_PAINEL = new Color(19, 42, 74);
            MARINHO_MEDIO = new Color(30, 62, 106);
            MARINHO_HOVER = new Color(43, 84, 140);
            MARINHO_BORDA = new Color(56, 102, 166);
            AZUL_PASTEL = new Color(200, 225, 248);
            BRANCO = Color.WHITE;
            COR_LETRA = new Color(252, 165, 165);
        }
        
        painelPrincipal.removeAll();
        painelPrincipal.add(criarTelaMenu(), "MENU");
        painelPrincipal.add(criarTelaPosicionamento(), "POSICIONAMENTO");
        painelPrincipal.add(criarTelaBatalha(), "BATALHA");
        painelPrincipal.revalidate();
        painelPrincipal.repaint();
        
        cards.show(painelPrincipal, "MENU");
    }

    private void iniciarNovoJogo() {
        Object[] modos = {"Humano vs Computador", "Humano vs Humano"};
        int modo = JOptionPane.showOptionDialog(this, "Escolha o modo de jogo:", "Modo de Jogo",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, modos, modos[0]);
        if (modo == JOptionPane.CLOSED_OPTION) return;

        String nome1 = JOptionPane.showInputDialog(this, "Nome do Jogador 1:", "Jogador 1");
        if (nome1 == null || nome1.trim().isEmpty()) return;

        if (modo == 0) {
            Object[] opcoes = {"Fácil", "Difícil"};
            int dif = JOptionPane.showOptionDialog(this, "Escolha a dificuldade:", "Dificuldade",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);
            if (dif == JOptionPane.CLOSED_OPTION) return;

            Dificuldade d = (dif == 1) ? Dificuldade.DIFICIL : Dificuldade.FACIL;
            partida = new Partida(nome1.trim(), d);
        } else {
            String nome2 = JOptionPane.showInputDialog(this, "Nome do Jogador 2:", "Jogador 2");
            if (nome2 == null || nome2.trim().isEmpty()) return;
            partida = new Partida(nome1.trim(), nome2.trim());
        }

        prepararPosicionamento(1);
        cards.show(painelPrincipal, "POSICIONAMENTO");
    }

    private void retomarJogo() {
        try {
            partida = GerenciadorArquivos.carregarPartida();
            iniciarBatalha();
            if (partida.isContraComputador() && !partida.isTurnoJogador1()) turnoComputador();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Nenhuma partida salva encontrada.");
        }
    }

    private void prepararPosicionamento(int numJogador) {
        jogadorPosicionando = numJogador;
        frotaParaPosicionar = Jogador.criarFrotaPadrao();
        indiceNavioAtual = 0;
        orientacaoAtual = Orientacao.HORIZONTAL;
        atualizarTelaPosicionamento();
    }

    private Tabuleiro getTabuleiroPosicionamentoAtual() {
        return (jogadorPosicionando == 1) ? partida.getJogador1().getTabuleiro() : partida.getJogador2().getTabuleiro();
    }

    private JPanel criarTelaPosicionamento() {
        JPanel p = new JPanel(new BorderLayout(15, 15));
        p.setBorder(new EmptyBorder(20, 20, 20, 20));
        p.setBackground(MARINHO_FUNDO);

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        topo.setBackground(MARINHO_PAINEL);
        topo.setBorder(BorderFactory.createLineBorder(MARINHO_BORDA, 1));

        lblInstrucaoPos.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblInstrucaoPos.setForeground(BRANCO);

        JButton btnRotacionar = criarBotaoMenu("Rotacionar", MARINHO_MEDIO, MARINHO_HOVER, BRANCO, MARINHO_BORDA);
        btnRotacionar.setPreferredSize(new Dimension(140, 36));
        JButton btnAleatorio = criarBotaoMenu("Aleatório", AZUL_PASTEL, BRANCO, MARINHO_FUNDO, AZUL_PASTEL);
        btnAleatorio.setPreferredSize(new Dimension(140, 36));

        btnRotacionar.addActionListener(e -> {
            orientacaoAtual = (orientacaoAtual == Orientacao.HORIZONTAL) ? Orientacao.VERTICAL : Orientacao.HORIZONTAL;
            atualizarTextoPosicionamento();
        });

        btnAleatorio.addActionListener(e -> {
            getTabuleiroPosicionamentoAtual().posicionarFrotaAleatoria(
                frotaParaPosicionar.subList(indiceNavioAtual, frotaParaPosicionar.size())
            );
            finalizarPosicionamentoJogadorAtual();
        });

        topo.add(lblInstrucaoPos);
        topo.add(btnRotacionar);
        topo.add(btnAleatorio);

        JPanel containerGrade = new JPanel(new GridBagLayout());
        containerGrade.setBackground(MARINHO_FUNDO);

        JPanel cardGrade = new JPanel(new BorderLayout());
        cardGrade.setBackground(MARINHO_PAINEL);
        cardGrade.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MARINHO_BORDA, 1),
            new EmptyBorder(10, 10, 10, 10)
        ));
        JPanel grade = montarGradeComCoordenadas(botoesPos, 0);
        grade.setPreferredSize(new Dimension(420, 420));
        cardGrade.add(grade, BorderLayout.CENTER);

        containerGrade.add(cardGrade);

        p.add(topo, BorderLayout.NORTH);
        p.add(containerGrade, BorderLayout.CENTER);
        return p;
    }

    private void clicarPosicionar(int l, int c) {
        if (indiceNavioAtual >= frotaParaPosicionar.size()) return;
        Navio atual = frotaParaPosicionar.get(indiceNavioAtual);
        try {
            getTabuleiroPosicionamentoAtual().posicionarNavio(atual, new Posicao(l, c), orientacaoAtual);
            indiceNavioAtual++;
            atualizarTelaPosicionamento();
            if (indiceNavioAtual >= frotaParaPosicionar.size()) {
                finalizarPosicionamentoJogadorAtual();
            }
        } catch (PosicaoInvalidaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Posição Inválida", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void finalizarPosicionamentoJogadorAtual() {
        if (jogadorPosicionando == 1 && !partida.isContraComputador()) {
            JOptionPane.showMessageDialog(this,
                "Frota de " + partida.getJogador1().getNome() + " pronta!\nPasse a vez para " + partida.getJogador2().getNome() + " posicionar.",
                "Troca de Jogador", JOptionPane.INFORMATION_MESSAGE);
            prepararPosicionamento(2);
        } else {
            iniciarBatalha();
        }
    }

    private void atualizarTextoPosicionamento() {
        if (indiceNavioAtual < frotaParaPosicionar.size()) {
            String nomeJog = (jogadorPosicionando == 1) ? partida.getJogador1().getNome() : partida.getJogador2().getNome();
            Navio n = frotaParaPosicionar.get(indiceNavioAtual);
            lblInstrucaoPos.setText("[" + nomeJog + "] " + n.getNome() + " (" + n.getTamanho() + " casas) • " + orientacaoAtual);
        }
    }

    private void atualizarTelaPosicionamento() {
        atualizarTextoPosicionamento();
        Tabuleiro tab = getTabuleiroPosicionamentoAtual();
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                Celula cel = tab.getCelula(i, j);
                botoesPos[i][j].atualizarEstado(cel.getEstado(), true, false);
            }
        }
    }

    private void iniciarBatalha() {
        lblTituloTab1.setText("FROTA DE " + partida.getJogador1().getNome().toUpperCase());
        lblTituloTab2.setText("FROTA DE " + partida.getJogador2().getNome().toUpperCase());
        atualizarTabuleirosBatalha();
        atualizarMensagemTurno();
        cards.show(painelPrincipal, "BATALHA");
    }

    private void atualizarMensagemTurno() {
        if (partida.isContraComputador()) {
            lblStatus.setText("Sua vez! Clique no tabuleiro inimigo para atirar.");
        } else {
            String atacante = partida.getJogadorAtual().getNome();
            String alvo = partida.getOponenteAtual().getNome();
            lblStatus.setText("Vez de " + atacante + " -> Ataque o tabuleiro de " + alvo + "!");
        }
    }

    private JPanel criarTelaBatalha() {
        JPanel p = new JPanel(new BorderLayout(15, 15));
        p.setBorder(new EmptyBorder(15, 20, 15, 20));
        p.setBackground(MARINHO_FUNDO);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(MARINHO_PAINEL);
        topo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MARINHO_BORDA, 1),
            new EmptyBorder(10, 18, 10, 18)
        ));

        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblStatus.setForeground(BRANCO);

        JButton btnSalvar = criarBotaoMenu("Salvar e Sair", AZUL_PASTEL, BRANCO, MARINHO_FUNDO, AZUL_PASTEL);
        btnSalvar.setPreferredSize(new Dimension(150, 34));
        btnSalvar.addActionListener(e -> {
            try {
                GerenciadorArquivos.salvarPartida(partida);
                JOptionPane.showMessageDialog(this, "Partida salva!");
                cards.show(painelPrincipal, "MENU");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Erro ao salvar."); }
        });

        topo.add(lblStatus, BorderLayout.WEST);
        topo.add(btnSalvar, BorderLayout.EAST);

        JPanel centro = new JPanel(new GridLayout(1, 2, 25, 0));
        centro.setBackground(MARINHO_FUNDO);
        centro.add(criarGradeBatalha(lblTituloTab1, botoesTab1, 1));
        centro.add(criarGradeBatalha(lblTituloTab2, botoesTab2, 2));

        JPanel legenda = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 6));
        legenda.setBackground(MARINHO_PAINEL);
        legenda.setBorder(BorderFactory.createLineBorder(MARINHO_BORDA, 1));
        legenda.add(criarItemLegenda("Água", AZUL_PASTEL));
        legenda.add(criarItemLegenda("Tiro na Água", BRANCO));
        legenda.add(criarItemLegenda("Navio", MARINHO_MEDIO));
        legenda.add(criarItemLegenda("Acerto", COR_ACERTO));
        legenda.add(criarItemLegenda("Afundado", MARINHO_FUNDO));

        p.add(topo, BorderLayout.NORTH);
        p.add(centro, BorderLayout.CENTER);
        p.add(legenda, BorderLayout.SOUTH);
        return p;
    }

    private JPanel criarItemLegenda(String texto, Color cor) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        item.setBackground(MARINHO_PAINEL);
        JPanel quadrado = new JPanel();
        quadrado.setPreferredSize(new Dimension(14, 14));
        quadrado.setBackground(cor);
        quadrado.setBorder(BorderFactory.createLineBorder(AZUL_PASTEL));
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(BRANCO);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        item.add(quadrado);
        item.add(lbl);
        return item;
    }

    private JPanel criarGradeBatalha(JLabel lblTitulo, CelulaBotao[][] matriz, int tipoGrade) {
        JPanel container = new JPanel(new BorderLayout(0, 8));
        container.setBackground(MARINHO_PAINEL);
        container.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MARINHO_BORDA, 1),
            new EmptyBorder(12, 10, 10, 10)
        ));

        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTitulo.setForeground(AZUL_PASTEL);
        container.add(lblTitulo, BorderLayout.NORTH);
        container.add(montarGradeComCoordenadas(matriz, tipoGrade), BorderLayout.CENTER);
        return container;
    }

    private void clicarTabuleiro1(int l, int c) {
        if (partida.isContraComputador() || partida.isTurnoJogador1()) return;
        processarTiroHumano(l, c);
    }

    private void clicarTabuleiro2(int l, int c) {
        if (!partida.isTurnoJogador1()) return;
        processarTiroHumano(l, c);
    }

    private void processarTiroHumano(int l, int c) {
        Jogador atacante = partida.getJogadorAtual();
        Jogador defensor = partida.getOponenteAtual();
        Tabuleiro tabAlvo = defensor.getTabuleiro();

        try {
            ResultadoTiro res = tabAlvo.receberTiro(new Posicao(l, c));
            atacante.registrarTiro(res != ResultadoTiro.AGUA);

            // EFEITOS SONOROS AQUI
            if (res == ResultadoTiro.AFUNDOU) EfeitosSonoros.tocarAfundou();
            else if (res == ResultadoTiro.ACERTO) EfeitosSonoros.tocarAcerto();
            else EfeitosSonoros.tocarErro();

            String coord = "" + (char) ('A' + c) + (l + 1);
            String msgResultado = (res == ResultadoTiro.AFUNDOU)
                ? tabAlvo.getCelula(l, c).getNavio().getMensagemAfundado()
                : res.toString();

            atualizarTabuleirosBatalha();

            if (tabAlvo.todosAfundados()) {
                encerrarPartida(atacante, false);
                return;
            }

            if (atacante.atingiuLimiteAgua()) {
                encerrarPartida(defensor, true);
                return;
            }

            partida.alternarTurno();

            if (partida.isContraComputador()) {
                lblStatus.setText("Você atirou em " + coord + ": " + msgResultado + " • Tiros na água: " + atacante.getTirosAgua() + "/" + Jogador.LIMITE_AGUA);
                Timer timer = new Timer(600, e -> turnoComputador());
                timer.setRepeats(false);
                timer.start();
            } else {
                String proximo = partida.getJogadorAtual().getNome();
                String alvoProximo = partida.getOponenteAtual().getNome();
                lblStatus.setText(atacante.getNome() + " atirou em " + coord + " (" + msgResultado + ", água: " + atacante.getTirosAgua() + "/" + Jogador.LIMITE_AGUA + ") • Vez de " + proximo + " atacar " + alvoProximo);
            }

        } catch (TiroRepetidoException ex) {
            lblStatus.setText(ex.getMessage());
        }
    }

    private void turnoComputador() {
        JogadorComputador pc = (JogadorComputador) partida.getJogador2();
        Tabuleiro tabHumano = partida.getJogador1().getTabuleiro();
        Posicao alvo = pc.escolherAlvo(tabHumano);

        try {
            ResultadoTiro res = tabHumano.receberTiro(alvo);
            pc.registrarTiro(res != ResultadoTiro.AGUA);
            
            // EFEITOS SONOROS NO TIRO DO COMPUTADOR
            if (res == ResultadoTiro.AFUNDOU) EfeitosSonoros.tocarAfundou();
            else if (res == ResultadoTiro.ACERTO) EfeitosSonoros.tocarAcerto();
            else EfeitosSonoros.tocarErro();

            if (res != ResultadoTiro.AGUA) {
                pc.notificarAcerto(alvo, tabHumano);
            }
            String coord = "" + (char) ('A' + alvo.coluna) + (alvo.linha + 1);
            lblStatus.setText("Computador atirou em " + coord + ": " + res + " • Sua vez! (água do PC: " + pc.getTirosAgua() + "/" + Jogador.LIMITE_AGUA + ")");
            atualizarTabuleirosBatalha();

            if (tabHumano.todosAfundados()) {
                encerrarPartida(pc, false);
                return;
            }

            if (pc.atingiuLimiteAgua()) {
                encerrarPartida(partida.getJogador1(), true);
                return;
            }
            partida.alternarTurno();
        } catch (TiroRepetidoException ignored) {}
    }

    private void atualizarTabuleirosBatalha() {
        boolean mostrarNaviosTab1 = partida.isContraComputador();
        pintarTabuleiro(partida.getJogador1().getTabuleiro(), botoesTab1, mostrarNaviosTab1);
        pintarTabuleiro(partida.getJogador2().getTabuleiro(), botoesTab2, false);
    }

    private void pintarTabuleiro(Tabuleiro tab, CelulaBotao[][] botoes, boolean mostrarNavios) {
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                Celula cel = tab.getCelula(i, j);
                boolean afundado = (cel.getNavio() != null && cel.getNavio().estaAfundado());
                botoes[i][j].atualizarEstado(cel.getEstado(), mostrarNavios, afundado);
            }
        }
    }

    private void encerrarPartida(Jogador vencedor, boolean porAgua) {
        partida.finalizarTempo();

        // Ranking só para vitória por afundar a frota inimiga
        if (!porAgua && !(vencedor instanceof JogadorComputador)) {
            GerenciadorArquivos.salvarRanking(
                vencedor.getNome(), vencedor.getTirosDisparados(), vencedor.getPrecisao(), partida.getDuracaoSegundos()
            );
        }

        String resumo = String.format(
            "%sVencedor: %s\nTiros: %d\nPrecisão: %.1f%%",
            porAgua ? "voce atingiu 7 tiros bobao!! LOSERR\n" : "",
            vencedor.getNome(),
            vencedor.getTirosDisparados(),
            vencedor.getPrecisao()
        );
        JOptionPane.showMessageDialog(this, resumo, "Fim de Jogo", JOptionPane.INFORMATION_MESSAGE);
        cards.show(painelPrincipal, "MENU");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BatalhaNavalGUI().setVisible(true));
    }
}