package util;

import javax.sound.sampled.*;
import java.net.URL;

public class Som {

    private static boolean mutado = false;
    private static Clip musicaAtual;
    private static String arquivoMusicaAtual;

    public static void tocarMusica(String arquivo) {
        if (arquivo.equals(arquivoMusicaAtual) && musicaAtual != null && musicaAtual.isRunning()) {
            return;
        }
        pararMusica();
        try {
            Clip clip = abrir(arquivo);
            musicaAtual = clip;
            arquivoMusicaAtual = arquivo;
            aplicarMudo(clip);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception e) {
            System.err.println("Não foi possível tocar a música " + arquivo + ": " + e.getMessage());
        }
    }

    public static void pararMusica() {
        if (musicaAtual != null) {
            musicaAtual.stop();
            musicaAtual.close();
            musicaAtual = null;
            arquivoMusicaAtual = null;
        }
    }

    public static void tocarEfeito(String arquivo) {
        if (mutado) return;
        try {
            Clip clip = abrir(arquivo);
            clip.addLineListener(evento -> {
                if (evento.getType() == LineEvent.Type.STOP) {
                    clip.close();   // libera o recurso quando termina
                }
            });
            clip.start();
        } catch (Exception e) {
            System.err.println("Não foi possível tocar o efeito " + arquivo + ": " + e.getMessage());
        }
    }

    public static void alternarMudo() {
        mutado = !mutado;
        if (musicaAtual != null) {
            aplicarMudo(musicaAtual);
        }
    }

    public static boolean isMutado() {
        return mutado;
    }

    private static Clip abrir(String arquivo) throws Exception {
        URL url = Som.class.getResource("/som/" + arquivo);
        if (url == null) {
            throw new IllegalStateException("Som não encontrado: " + arquivo);
        }
        try (AudioInputStream audio = AudioSystem.getAudioInputStream(url)) {
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            return clip;
        }
    }

    private static void aplicarMudo(Clip clip) {
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl volume = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            volume.setValue(mutado ? volume.getMinimum() : 0f);
        }
    }
}