package view;

import model.Embarcacao;
import model.Jogo;
import util.FontProvider;
import util.ImageProvider;
import util.Som;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import java.awt.geom.Area;

import util.BotaoImagem;

public class Tabuleiro extends JFrame {


    private final Font MICHROMA = FontProvider.gerarMichroma();

    public Tabuleiro(Jogo jogo) {

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Batalha Naval");
        setIconImage(ImageProvider.carregar("icone.png"));
        Som.tocarMusica("som-mar.wav");
        setLayout(new BorderLayout());
        setSize(800, 600);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        montarJogo(jogo);
    }

    private void montarJogo(Jogo jogo) {
        JPanel fundo = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Image img = ImageProvider.carregar("fundo.gif");
                int iw = img.getWidth(null);
                int ih = img.getHeight(null);

                double escala = Math.max((double) getWidth() / iw, (double) getHeight() / ih);
                int w = (int) (iw * escala);
                int h = (int) (ih * escala);
                int x = (getWidth() - w) / 2;
                int y = (getHeight() - h) / 2;

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(img, x, y, w, h, this);
                g2.dispose();
            }
        };
        setContentPane(fundo);
        int n = jogo.getMatriz().length;
        boolean[][] atingido = new boolean[n][n];
        boolean[][] tiroNaAgua = new boolean[n][n];
        boolean[] revelarTodos = {false};
        JPanel tabuleiroMatriz = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                int colunas = jogo.getMatriz().length + 1;
                Component primeira = getComponent(colunas + 1);            // casa A1
                Component ultima = getComponent(getComponentCount() - 1);  // última casa

                int x = primeira.getX();
                int y = primeira.getY();
                int larg = ultima.getX() + ultima.getWidth() - x;
                int alt = ultima.getY() + ultima.getHeight() - y;

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(ImageProvider.carregar("agua.png"), x, y, larg, alt, null);
                g2.dispose();
            }

            @Override
            protected void paintChildren(Graphics g) {
                super.paintChildren(g);

                int colunas = jogo.getMatriz().length + 1;

                for (Embarcacao embarcacao : jogo.getEmbarcacoes()) {
                    if (embarcacao.getPartesAtingidas() == 0 && !revelarTodos[0]) continue;

                    Area visivel = new Area();
                    for (int parte = 0; parte < embarcacao.getTamanho(); parte++) {
                        int linha = embarcacao.isHorizontal() ? embarcacao.getLinha() : embarcacao.getLinha() + parte;
                        int coluna = embarcacao.isHorizontal() ? embarcacao.getColuna() + parte : embarcacao.getColuna();

                        if (revelarTodos[0] || atingido[linha][coluna]) {
                            Component casaAtingida = getComponent((linha + 1) * colunas + (coluna + 1));
                            visivel.add(new Area(casaAtingida.getBounds()));
                        }
                    }

                    int indice = (embarcacao.getLinha() + 1) * colunas + (embarcacao.getColuna() + 1);
                    Component casa = getComponent(indice);
                    Image img = ImageProvider.carregar(embarcacao.getArquivoImagem());

                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g2.clip(visivel);

                    if (embarcacao.isHorizontal() || embarcacao.getTamanho() == 1) {
                        int larguraImg = casa.getWidth() * embarcacao.getTamanho();
                        g2.drawImage(img, casa.getX(), casa.getY(), larguraImg, casa.getHeight(), null);
                    } else {
                        int comprimento = casa.getHeight() * embarcacao.getTamanho();
                        g2.translate(casa.getX() + casa.getWidth(), casa.getY());
                        g2.rotate(Math.PI / 2);
                        g2.drawImage(img, 0, 0, comprimento, casa.getWidth(), null);
                    }

                    g2.dispose();
                }
                Image marcador = ImageProvider.carregar("acerto.png");
                Image marcadorAgua = ImageProvider.carregar("tiro-agua.png");
                Graphics2D gm = (Graphics2D) g.create();
                gm.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                for (int lin = 0; lin < atingido.length; lin++) {
                    for (int col = 0; col < atingido[lin].length; col++) {
                        Component celula = getComponent((lin + 1) * colunas + (col + 1));

                        if (atingido[lin][col]) {
                            gm.drawImage(marcador, celula.getX(), celula.getY(),
                                    celula.getWidth(), celula.getHeight(), null);
                        } else if (tiroNaAgua[lin][col]) {
                            gm.drawImage(marcadorAgua, celula.getX(), celula.getY(),
                                    celula.getWidth(), celula.getHeight(), null);
                        }
                    }
                }
                gm.dispose();
            }
        };
        int[][] matriz = jogo.getMatriz();
        int tamanhoMatriz = matriz.length;

        //painel do tabuleiro
        tabuleiroMatriz.setLayout(
                new GridLayout(tamanhoMatriz + 1, tamanhoMatriz + 1)
        );
        tabuleiroMatriz.setPreferredSize(new Dimension(450, 450));

        JLabel mensagemTiro = new JLabel(" ");
        mensagemTiro.setFont(MICHROMA.deriveFont(22f));
        mensagemTiro.setForeground(Color.WHITE);
        mensagemTiro.setHorizontalAlignment(SwingConstants.CENTER);
        mensagemTiro.setPreferredSize(new Dimension(700, 30));

        JLabel totalTirosTxt = new JLabel("Total de tiros restantes: ");
        totalTirosTxt.setFont(MICHROMA.deriveFont(22f));
        totalTirosTxt.setForeground(Color.WHITE);

        JLabel totalTirosInt = new JLabel(String.valueOf(jogo.getTotalTirosRestantes()));
        totalTirosInt.setFont(MICHROMA.deriveFont(30f));
        totalTirosInt.setForeground(Color.WHITE);

        JLabel resultado = new JLabel();
        resultado.setFont(MICHROMA.deriveFont(30f));
        resultado.setForeground(Color.WHITE);

        JPanel listaEmbarcacoes = new JPanel();
        listaEmbarcacoes.setLayout(new BoxLayout(listaEmbarcacoes, BoxLayout.Y_AXIS));
        Map<Embarcacao, JLabel> listaLabelsEmbarcacao = new HashMap<>();


        Map<Integer, String> letras = new LinkedHashMap<>();
        letras.put(1, "A");
        letras.put(2, "B");
        letras.put(3, "C");
        letras.put(4, "D");
        letras.put(5, "E");
        letras.put(6, "F");
        letras.put(7, "G");
        letras.put(8, "H");

        for (int i = 0; i <= tamanhoMatriz; i++) {
            for (int j = 0; j <= tamanhoMatriz; j++) {

                if (i == 0 && j == 0) {
                    tabuleiroMatriz.add(new JLabel(""));

                } else if (i == 0) {
                    JLabel letra = new JLabel(letras.get(j));
                    letra.setFont(MICHROMA.deriveFont(30f));
                    letra.setForeground(Color.WHITE);
                    letra.setHorizontalAlignment(SwingConstants.CENTER);
                    tabuleiroMatriz.add(letra);

                } else if (j == 0) {
                    JLabel numero = new JLabel(String.valueOf(i));
                    numero.setFont(MICHROMA.deriveFont(30f));
                    numero.setForeground(Color.WHITE);
                    numero.setHorizontalAlignment(SwingConstants.CENTER);
                    tabuleiroMatriz.add(numero);

                } else {
                    JButton posicao = new JButton() {
                        @Override
                        protected void paintComponent(Graphics g) {
                            super.paintComponent(g);
                            if (isEnabled() && getModel().isRollover()) {
                                g.setColor(new Color(0, 0, 0, 70));
                                g.fillRect(0, 0, getWidth(), getHeight());
                            }
                        }
                    };
                    posicao.setRolloverEnabled(true);
                    posicao.setContentAreaFilled(false);
                    posicao.setOpaque(false);
                    posicao.setFocusPainted(false);
                    posicao.addChangeListener(e -> tabuleiroMatriz.repaint());

                    int linhaMatriz = i - 1;
                    int colunaMatriz = j - 1;


                    posicao.addActionListener(e -> {
                        int tiro = matriz[linhaMatriz][colunaMatriz];

                        if (tiro == -1) {
                            tiroNaAgua[linhaMatriz][colunaMatriz] = true;
                            Som.tocarEfeito("acerto-agua.wav");
                            mensagemTiro.setText("Você acertou a água no " + letras.get(colunaMatriz + 1) + (linhaMatriz + 1) +
                                    "!");
                        } else {
                            atingido[linhaMatriz][colunaMatriz] = true;
                            Som.tocarEfeito("acerto-embarcacao.wav");
                            Embarcacao embarcacao = jogo.qualBarcoAcertou(linhaMatriz, colunaMatriz);
                            if (jogo.registrarAcerto(embarcacao)) {
                                mensagemTiro.setText("Você acertou e afundou o " + embarcacao.getNome() + " no " + letras.get(colunaMatriz + 1) + (linhaMatriz + 1) +
                                        "!");

                                JLabel label = listaLabelsEmbarcacao.get(embarcacao);
                                label.setEnabled(false);
                                listaEmbarcacoes.revalidate();
                                listaEmbarcacoes.repaint();

                            } else {
                                mensagemTiro.setText("Você acertou o " + embarcacao.getNome() + " no " + letras.get(colunaMatriz + 1) + (linhaMatriz + 1) +
                                        "!");
                            }
                        }

                        jogo.registrarTiro();
                        totalTirosInt.setText(String.valueOf(jogo.getTotalTirosRestantes()));
                        posicao.setEnabled(false);

                        resultado.setText(jogo.seGanhou());

                        if (jogo.seGanhou().equals("Você ganhou!") || jogo.seGanhou().equals("Você perdeu!")) {
                            if (jogo.seGanhou().equals("Você perdeu!")) {
                                revelarTodos[0] = true;
                            }
                            for (Component c : tabuleiroMatriz.getComponents()) {
                                if (c instanceof JButton) {
                                    c.setEnabled(false);
                                }
                            }
                        }

                        tabuleiroMatriz.repaint();
                    });

                    tabuleiroMatriz.add(posicao);
                }
            }
        }


        JPanel conteudoDireita = new JPanel();
        conteudoDireita.setLayout(new BoxLayout(conteudoDireita, BoxLayout.Y_AXIS));

        totalTirosTxt.setAlignmentX(Component.CENTER_ALIGNMENT);
        totalTirosInt.setAlignmentX(Component.CENTER_ALIGNMENT);
        resultado.setAlignmentX(Component.CENTER_ALIGNMENT);

        conteudoDireita.add(totalTirosTxt);
        conteudoDireita.add(totalTirosInt);
        conteudoDireita.add(Box.createVerticalStrut(15));
        conteudoDireita.add(resultado);

        JPanel painelInferior = new JPanel(new FlowLayout(FlowLayout.CENTER));
        painelInferior.add(mensagemTiro);

        JPanel painelMeio = new JPanel(new GridBagLayout());
        painelMeio.add(tabuleiroMatriz);

        JPanel painelDireita = new JPanel(new BorderLayout());
        painelDireita.add(conteudoDireita, BorderLayout.NORTH);

        JPanel conteudoEsquerda = new JPanel();
        conteudoEsquerda.setLayout(new BoxLayout(conteudoEsquerda, BoxLayout.Y_AXIS));

        JLabel embarcacoesTotais = new JLabel("Embarcações restantes:");
        embarcacoesTotais.setFont(MICHROMA.deriveFont(22f));
        embarcacoesTotais.setForeground(Color.WHITE);
        embarcacoesTotais.setAlignmentX(Component.CENTER_ALIGNMENT);


        for (Embarcacao embarcacao : jogo.getEmbarcacoes()) {
            String casaTxt;
            if (embarcacao.getTamanho() == 1) casaTxt = " casa";
            else casaTxt = " casas";
            JLabel nome = new JLabel();

            Image img = ImageProvider.carregar(embarcacao.getArquivoImagem());
            int larguraImagem = embarcacao.getTamanho() * 40;
            nome.setIcon(new ImageIcon(img.getScaledInstance(larguraImagem, 40, Image.SCALE_SMOOTH)));

            nome.setFont(MICHROMA.deriveFont(20f));
            nome.setForeground(Color.WHITE);
            nome.setAlignmentX(Component.CENTER_ALIGNMENT);
            listaEmbarcacoes.add(nome);
            listaLabelsEmbarcacao.put(embarcacao, nome);
        }

        conteudoEsquerda.add(embarcacoesTotais);
        conteudoEsquerda.add(listaEmbarcacoes);


        JPanel painelEsquerda = new JPanel(new BorderLayout());
        painelEsquerda.add(conteudoEsquerda, BorderLayout.NORTH);

        int alturaLinha = tabuleiroMatriz.getPreferredSize().height / (tamanhoMatriz + 15);

        painelDireita.setBorder(BorderFactory.createEmptyBorder(alturaLinha, 0, 0, 0));
        painelEsquerda.setBorder(BorderFactory.createEmptyBorder(alturaLinha, 0, 0, 0));

        int largura = Math.max(
                painelEsquerda.getPreferredSize().width,
                painelDireita.getPreferredSize().width
        );
        largura = Math.min(largura, 350);

        int altura = Math.max(
                painelEsquerda.getPreferredSize().height,
                painelDireita.getPreferredSize().height
        );

        painelEsquerda.setPreferredSize(new Dimension(largura, altura));
        painelDireita.setPreferredSize(new Dimension(largura, altura));


        JPanel linhaJogo = new JPanel(new BorderLayout(30, 0));
        linhaJogo.add(painelEsquerda, BorderLayout.WEST);
        linhaJogo.add(painelMeio, BorderLayout.CENTER);
        linhaJogo.add(painelDireita, BorderLayout.EAST);
        linhaJogo.add(painelInferior, BorderLayout.SOUTH);


        JPanel painelCentral = new JPanel(new GridBagLayout());
        painelCentral.add(linhaJogo);

        JPanel botoesDireita = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton btnReiniciar = new BotaoImagem("Reiniciar");
        btnReiniciar.setFont(MICHROMA.deriveFont(20f));
        btnReiniciar.setFocusPainted(false);

        JButton btnVoltar = new BotaoImagem("Voltar");
        btnVoltar.setFont(MICHROMA.deriveFont(20f));
        btnVoltar.setFocusPainted(false);

        botoesDireita.add(btnReiniciar);
        botoesDireita.add(btnVoltar);

        JPanel botaoEsquerda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnInfoEmbarcacoes = new BotaoImagem("Informações");
        btnInfoEmbarcacoes.setFont(MICHROMA.deriveFont(20f));
        btnInfoEmbarcacoes.setFocusPainted(false);
        botaoEsquerda.add(btnInfoEmbarcacoes);

        JPanel painelSuperior = new JPanel(new BorderLayout());
        painelSuperior.add(botaoEsquerda, BorderLayout.WEST);
        painelSuperior.add(botoesDireita, BorderLayout.EAST);

        add(painelSuperior, BorderLayout.NORTH);
        add(painelCentral, BorderLayout.CENTER);
        add(new ControleSom(), BorderLayout.SOUTH);

        tornarTransparente(getContentPane());
        linhaJogo.setOpaque(false);
        linhaJogo.setBackground(new Color(238, 238, 238));
        revalidate();
        repaint();

        btnInfoEmbarcacoes.addActionListener(e -> {
            Map<String, JLabel> tipos = new LinkedHashMap<>();

            for (Embarcacao embarcacao : jogo.getEmbarcacoes()) {
                if (tipos.containsKey(embarcacao.getNome())) continue;

                String casaTxt = embarcacao.getTamanho() == 1 ? "casa" : "casas";
                JLabel embarcacaoLbl =
                        new JLabel(embarcacao.getNome() + " - " + embarcacao.getTamanho() + " " + casaTxt);
                embarcacaoLbl.setFont(MICHROMA.deriveFont(18f));
                embarcacaoLbl.setIconTextGap(15);

                Image embarcacaoImg = ImageProvider.carregar(embarcacao.getArquivoImagem());
                int larguraImagem = embarcacao.getTamanho() * 40;
                embarcacaoLbl.setIcon(new ImageIcon(
                        embarcacaoImg.getScaledInstance(larguraImagem, 40, Image.SCALE_SMOOTH)));

                tipos.put(embarcacao.getNome(), embarcacaoLbl);
            }

            JPanel painel = new JPanel();
            painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));

            for (JLabel lbl : tipos.values()) {
                painel.add(lbl);
                painel.add(Box.createVerticalStrut(8));
            }

            JOptionPane.showMessageDialog(
                    this,
                    painel,
                    "Informações das embarcações",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        btnVoltar.addActionListener(e -> {
            Menu menu = new Menu();
            menu.setVisible(true);
            dispose();
        });

        btnReiniciar.addActionListener(e -> {
            montarJogo(jogo.reiniciar());
        });
    }

    private void tornarTransparente(Container container) {
        for (Component componente : container.getComponents()) {
            if (componente instanceof JPanel painel) {
                painel.setOpaque(false);
            }
            if (componente instanceof Container filho) {
                tornarTransparente(filho);
            }
        }
    }
}