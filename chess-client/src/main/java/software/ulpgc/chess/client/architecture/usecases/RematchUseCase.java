package software.ulpgc.chess.client.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.client.architecture.ports.ChessServicePort;

public final class RematchUseCase {
    private final ChessServicePort service;

    public RematchUseCase(ChessServicePort service) {
        this.service = service;
    }

    public Game execute(String roomCode, String player) {
        if (roomCode == null || roomCode.isBlank() || player == null || player.isBlank()) {
            throw new IllegalStateException("Debes estar dentro de una sala para pedir revancha");
        }
        return service.requestRematch(roomCode, player);
    }
}