package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.in.PlayMoveUseCase;
import software.ulpgc.chess.architecture.ports.out.GameStore;
import software.ulpgc.chess.architecture.ports.out.RoomNotifier;
import software.ulpgc.chess.architecture.ports.out.RoomStore;
import java.util.NoSuchElementException;

public final class PlayMove implements PlayMoveUseCase {
    private final RoomStore roomStore;
    private final GameStore gameStore;
    private final MoveValidator validator;
    private final RoomNotifier notifier;

    public PlayMove(RoomStore roomStore, GameStore gameStore, MoveValidator validator, RoomNotifier notifier) {
        this.roomStore = roomStore;
        this.gameStore = gameStore;
        this.validator = validator;
        this.notifier = notifier;
    }

    @Override
    public Game execute(String roomCode, String player, Move move) {
        Room room = findRoom(roomCode);
        Game current = findGame(room.gameId());
        ensureCanMove(room, player, current);
        Game updated = current.play(move, validator);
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

    private void ensureCanMove(Room room, String player, Game game) {
        if (!room.canMove(player, game)) {
            throw new IllegalStateException("Player cannot move now");
        }
    }
}