package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.in.JoinRoomUseCase;
import software.ulpgc.chess.architecture.ports.out.GameStore;
import software.ulpgc.chess.architecture.ports.out.RoomNotifier;
import software.ulpgc.chess.architecture.ports.out.RoomStore;
import java.util.NoSuchElementException;

public final class JoinRoom implements JoinRoomUseCase {
    private final RoomStore roomStore;
    private final GameStore gameStore;
    private final RoomNotifier notifier;

    public JoinRoom(RoomStore roomStore, RoomNotifier notifier) {
        this(roomStore, null, notifier);
    }

    public JoinRoom(RoomStore roomStore, GameStore gameStore, RoomNotifier notifier) {
        this.roomStore = roomStore;
        this.gameStore = gameStore;
        this.notifier = notifier;
    }

    @Override
    public Room execute(String roomCode, String playerName) {
        String normalized = roomCode == null ? "" : roomCode.trim().toUpperCase();
        Room existing = roomStore.load(normalized)
                .orElseThrow(() -> new NoSuchElementException("Room not found"));
        Room joined = existing.join(playerName);
        roomStore.save(joined);
        if (gameStore != null) {
            gameStore.load(joined.gameId()).ifPresent(game -> {
                Game started = game.startClock(System.currentTimeMillis());
                gameStore.save(started);
                notifier.notifyGameUpdated(joined.code(), started);
            });
        }
        return joined;
    }
}