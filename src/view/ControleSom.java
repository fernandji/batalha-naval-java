package view;

import util.ImageProvider;
import util.Som;

import javax.swing.*;
import java.awt.*;

public class ControleSom extends JPanel {

    public ControleSom() {
        super(new FlowLayout(FlowLayout.LEFT, 10, 5));
        setOpaque(false);

        JButton btnMudo = new JButton();
        btnMudo.setContentAreaFilled(false);   // tira o visual padrão do botão
        btnMudo.setBorderPainted(false);
        btnMudo.setFocusPainted(false);
        btnMudo.setOpaque(false);
        btnMudo.setMargin(new Insets(0, 0, 0, 0));
        btnMudo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnMudo.setToolTipText("Mutar / desmutar");
        atualizarIcone(btnMudo);

        JSlider volume = new JSlider(0, 100, Math.round(Som.getVolume() * 100));
        volume.setOpaque(false);
        volume.setPreferredSize(new Dimension(150, 30));

        btnMudo.addActionListener(e -> {
            Som.alternarMudo();
            atualizarIcone(btnMudo);
        });

        volume.addChangeListener(e -> {
            Som.setVolume(volume.getValue() / 100f);
            if (Som.isMutado() && volume.getValue() > 0) {
                Som.alternarMudo();
                atualizarIcone(btnMudo);
            }
        });

        add(btnMudo);
        add(volume);
    }

    private void atualizarIcone(JButton botao) {
        String arquivo = Som.isMutado() ? "botaomutado.png" : "botaosom.png";
        botao.setIcon(new ImageIcon(ImageProvider.carregar(arquivo)));
    }
}