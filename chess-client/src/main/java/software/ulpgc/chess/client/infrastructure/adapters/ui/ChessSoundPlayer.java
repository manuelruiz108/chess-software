package software.ulpgc.chess.client.infrastructure.adapters.ui;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.State;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ChessSoundPlayer {
    private static final float SAMPLE_RATE = 44_100f;
    private static final ExecutorService AUDIO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "chess-sound-player");
        thread.setDaemon(true);
        return thread;
    });

    private ChessSoundPlayer() {
    }

    public static void playForGame(Game game) {
        if (game.state() == State.FINISHED) {
            playGameEnd();
            return;
        }
        if (game.moves().isEmpty()) {
            return;
        }
        playForMove(game.moves().get(game.moves().size() - 1));
    }

    public static void playForMove(Move move) {
        String san = move.san();
        if (san.endsWith("#")) {
            playGameEnd();
        } else if (san.endsWith("+")) {
            playCheck();
        } else if (san.contains("x")) {
            playCapture();
        } else {
            playMove();
        }
    }

    public static void playMove() {
        AUDIO_EXECUTOR.execute(() -> emitTone(260, 55, 0.35, true));
    }

    public static void playCapture() {
        AUDIO_EXECUTOR.execute(() -> {
            emitTone(185, 45, 0.45, true);
            emitTone(330, 65, 0.40, true);
        });
    }

    public static void playCheck() {
        AUDIO_EXECUTOR.execute(() -> {
            emitTone(587, 75, 0.40, false);
            emitTone(784, 110, 0.45, false);
        });
    }

    public static void playGameEnd() {
        AUDIO_EXECUTOR.execute(() -> {
            emitTone(523, 95, 0.38, false);
            emitTone(659, 95, 0.38, false);
            emitTone(784, 170, 0.42, false);
        });
    }

    private static void emitTone(double frequencyHz, int durationMs, double volume, boolean percussive) {
        int totalSamples = (int) ((durationMs / 1000.0) * SAMPLE_RATE);
        byte[] buffer = new byte[totalSamples * 2];
        for (int i = 0; i < totalSamples; i++) {
            double progress = (double) i / totalSamples;
            double envelope = percussive ? Math.pow(1.0 - progress, 2.2) : Math.sin(Math.PI * progress);
            double wave = Math.sin(2.0 * Math.PI * frequencyHz * i / SAMPLE_RATE);
            if (percussive) {
                wave += 0.35 * Math.sin(4.0 * Math.PI * frequencyHz * i / SAMPLE_RATE);
            }
            short sample = (short) (wave * envelope * volume * Short.MAX_VALUE);
            buffer[i * 2] = (byte) (sample & 0xFF);
            buffer[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
        }
        AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
        try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
            line.open(format);
            line.start();
            line.write(buffer, 0, buffer.length);
            line.drain();
        } catch (LineUnavailableException ignored) {
        }
    }
}