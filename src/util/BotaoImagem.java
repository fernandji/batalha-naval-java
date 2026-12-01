package util;

import javax.swing.*;
import java.awt.*;

public class BotaoImagem extends JButton {

    private final Image imagem;


    public BotaoImagem(String texto) {
        this(texto, "botao.png");
    }


    public BotaoImagem(String texto, String arquivoImagem) {
        super(texto);
        this.imagem = ImageProvider.carregar(arquivoImagem);

        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setForeground(Color.WHITE);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(imagem.getWidth(null), imagem.getHeight(null)));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        g2.drawImage(imagem, 0, 0, getWidth(), getHeight(), this);

        if (getModel().isRollover()) {
            g2.drawImage(imagem, 0, 0, getWidth(), getHeight(), this);
        }
        g2.dispose();

        super.paintComponent(g);
    }
}