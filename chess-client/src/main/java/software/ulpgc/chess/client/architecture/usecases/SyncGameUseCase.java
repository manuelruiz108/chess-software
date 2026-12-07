package software.ulpgc.chess.client.architecture.usecases;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.client.architecture.ports.ChessServicePort;
import java.util.List;

public final class SyncGameUseCase {
    private final ChessServicePort service;

    public SyncGameUseCase(ChessServicePort service) {
        this.service = service;
    }

    public Game current(String gameId) {
        return service.fetchGame(gameId);
    }

    public List<Game> history() {
        return service.fetchHistory();
    }

    public void subscribe(String roomCode, Runnable onUpdate) {
        service.subscribeRoom(roomCode, onUpdate);
    }

    public Room room(String roomCode) {
        return service.fetchRoom(roomCode);
    }
}