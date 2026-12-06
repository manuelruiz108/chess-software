package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.ports.in.RequestRematchUseCase;
import software.ulpgc.chess.architecture.ports.out.GameStore;
import software.ulpgc.chess.architecture.ports.out.RoomNotifier;
import software.ulpgc.chess.architecture.ports.out.RoomStore;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

public final class RequestRematch implements RequestRematchUseCase {
    private final RoomStore roomStore;
    private final GameStore gameStore;
    private final RoomNotifier notifier;

    public RequestRematch(RoomStore roomStore, GameStore gameStore, RoomNotifier notifier) {
        this.roomStore = roomStore;
        this.gameStore = gameStore;
        this.notifier = notifier;
    }

    @Override
    public Game execute(String roomCode, String player) {
        Room room = findRoom(roomCode);
        if (!room.isFull()) {
            throw new IllegalStateException("Falta el rival en la sala");
        }
        Color sender = room.colorOf(player)
                .orElseThrow(() -> new IllegalStateException("El jugador no pertenece a esta sala"));
        Game current = findGame(room.gameId());
        if (current.nextGameId().isPresent()) {
            return findGame(current.nextGameId().get());
        }
        Optional<Color> requester = current.rematchRequestedBy();
        if (requester.isEmpty() || requester.get() == sender) {
            Game requested = current.requestRematch(sender);
            gameStore.save(requested);
            notifier.notifyGameUpdated(room.code(), requested);
            return requested;
        }
        Game nextGame = Game.create(UUID.randomUUID().toString(), current.timeControl())
                .startClock(System.currentTimeMillis());
        Room rotatedRoom = room.withNextGame(nextGame.id(), true);
        Game archivedPrevious = current.linkNextGame(nextGame.id());
        gameStore.save(archivedPrevious);
        gameStore.save(nextGame);
        roomStore.save(rotatedRoom);
        notifier.notifyGameUpdated(room.code(), nextGame);
        return nextGame;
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