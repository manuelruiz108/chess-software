package software.ulpgc.chess.client.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.client.architecture.ports.ChessServicePort;

public final class CheckTimeoutUseCase {
    private final ChessServicePort service;

    public CheckTimeoutUseCase(ChessServicePort service) {
        this.service = service;
    }

    public Game execute(String roomCode) {
        return service.checkTimeout(roomCode);
    }
}