package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.ports.in.OfferDrawUseCase;
import software.ulpgc.chess.architecture.ports.out.GameStore;
import software.ulpgc.chess.architecture.ports.out.RoomNotifier;
import software.ulpgc.chess.architecture.ports.out.RoomStore;
import java.util.NoSuchElementException;

public final class OfferDraw implements OfferDrawUseCase {
    private final RoomStore roomStore;
    private final GameStore gameStore;
    private final RoomNotifier notifier;

    public OfferDraw(RoomStore roomStore, GameStore gameStore, RoomNotifier notifier) {
        this.roomStore = roomStore;
        this.gameStore = gameStore;
        this.notifier = notifier;
    }

    @Override
    public Game execute(String roomCode, String player) {
        Room room = findRoom(roomCode);
        if (!room.isFull()) {
            throw new IllegalStateException("Esperando a que se una el rival");
        }
        Color sender = room.colorOf(player)
                .orElseThrow(() -> new IllegalStateException("El jugador no pertenece a esta sala"));
        Game current = findGame(room.gameId());
        Game updated = current.offerDraw(sender);
        gameStore.save(updated);
        notifier.notifyGameUpdated(room.code(), updated);
        return updated;
    }

    private Room findRoom(String roomCode) {
        String normalized = roomCode == null ? "" : roomCode.trim().toUpperCase();
        return roomStore.load(normalized)
                .orElseThrow(() -> new NoSuchElementException("Room not found"));
    }

    private Game findGame(String gameId) {
        return gameStore.load(gameId)
                .orElseThrow(() -> new NoSuchElementException("Game not found"));
    }
}