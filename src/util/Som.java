package util;

import javax.sound.sampled.*;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Som {

    private static final int COPIAS_POR_EFEITO = 3;
    private static final Map<String, Clip[]> efeitos = new ConcurrentHashMap<>();

    private static boolean mutado = false;
    private static float volume = 1.0f;
    private static Clip musicaAtual;
    private static String arquivoMusicaAtual;
    private static int geracao = 0;


    public static synchronized void tocarMusica(String arquivo) {
        if (arquivo.equals(arquivoMusicaAtual)) {
            return;
        }
        pararMusica();
        arquivoMusicaAtual = arquivo;
        int minhaGeracao = geracao;
        new Thread(() -> carregarEIniciar(arquivo, minhaGeracao)).start();
    }

    public static synchronized void pararMusica() {
        geracao++;
        if (musicaAtual != null) {
            musicaAtual.stop();
            musicaAtual.close();
            musicaAtual = null;
        }
        arquivoMusicaAtual = null;
    }

    private static void carregarEIniciar(String arquivo, int minhaGeracao) {
        try {
            Clip clip = abrir(arquivo);

            synchronized (Som.class) {
                if (minhaGeracao != geracao) {
                    clip.close();
                    return;
                }
                musicaAtual = clip;
                aplicarVolume(clip);
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            }
        } catch (Exception e) {
            System.err.println("Não foi possível tocar a música " + arquivo + ": " + e.getMessage());
            synchronized (Som.class) {
                if (minhaGeracao == geracao) {
                    arquivoMusicaAtual = null;
                }
            }
        }
    }


    public static void carregarEfeitos(String... arquivos) {
        new Thread(() -> {
            for (String arquivo : arquivos) {
                if (efeitos.containsKey(arquivo)) continue;
                try {
                    Clip[] copias = new Clip[COPIAS_POR_EFEITO];
                    for (int i = 0; i < copias.length; i++) {
                        copias[i] = abrir(arquivo);
                    }
                    efeitos.put(arquivo, copias);
                } catch (Exception e) {
                    System.err.println("Não foi possível carregar o efeito " + arquivo + ": " + e.getMessage());
                }
            }
        }).start();
    }

    public static void tocarEfeito(String arquivo) {
        if (mutado || volume <= 0f) return;

        Clip[] copias = efeitos.get(arquivo);
        if (copias == null) {
            carregarEfeitos(arquivo);   // ainda não estava pronto: prepara para as próximas vezes
            return;
        }

        Clip escolhido = copias[0];
        for (Clip clip : copias) {
            if (!clip.isRunning()) {    // usa uma cópia que não esteja tocando
                escolhido = clip;
                break;
            }
        }
        escolhido.stop();
        escolhido.setFramePosition(0);
        aplicarVolume(escolhido);
        escolhido.start();
    }

    public static synchronized void alternarMudo() {
        mutado = !mutado;
        if (musicaAtual != null) {
            aplicarVolume(musicaAtual);
        }
    }

    public static synchronized void setVolume(float novoVolume) {
        volume = Math.max(0f, Math.min(1f, novoVolume));
        if (musicaAtual != null) {
            aplicarVolume(musicaAtual);
        }
    }

    public static float getVolume() {
        return volume;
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

    private static void aplicarVolume(Clip clip) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) return;

        FloatControl controle = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        if (mutado || volume <= 0f) {
            controle.setValue(controle.getMinimum());
        } else {
            float decibeis = (float) (20.0 * Math.log10(volume));
            controle.setValue(Math.max(controle.getMinimum(), Math.min(decibeis, 0f)));
        }
    }
}