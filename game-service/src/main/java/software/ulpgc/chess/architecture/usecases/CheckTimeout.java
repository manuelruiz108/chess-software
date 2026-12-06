package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.ports.in.CheckTimeoutUseCase;
import software.ulpgc.chess.architecture.ports.out.GameStore;
import software.ulpgc.chess.architecture.ports.out.RoomNotifier;
import software.ulpgc.chess.architecture.ports.out.RoomStore;
import java.util.NoSuchElementException;

public final class CheckTimeout implements CheckTimeoutUseCase {
    private final RoomStore roomStore;
    private final GameStore gameStore;
    private final RoomNotifier notifier;

    public CheckTimeout(RoomStore roomStore, GameStore gameStore, RoomNotifier notifier) {
        this.roomStore = roomStore;
        this.gameStore = gameStore;
        this.notifier = notifier;
    }

    @Override
    public Game execute(String roomCode) {
        String normalized = roomCode == null ? "" : roomCode.trim().toUpperCase();
        Room room = roomStore.load(normalized)
                .orElseThrow(() -> new NoSuchElementException("Room not found"));
        Game current = gameStore.load(room.gameId())
                .orElseThrow(() -> new NoSuchElementException("Game not found"));
        Game updated = current.checkTimeout(System.currentTimeMillis());
        if (updated.state() == State.FINISHED && current.state() != State.FINISHED) {
            gameStore.save(updated);
            notifier.notifyGameUpdated(room.code(), updated);
        }
        return updated;
    }
}