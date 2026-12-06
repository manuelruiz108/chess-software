package software.ulpgc.chess.client.architecture.usecases;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.client.architecture.ports.ChessServicePort;

public final class CreateRoomUseCase {
    private final ChessServicePort service;

    public CreateRoomUseCase(ChessServicePort service) {
        this.service = service;
    }

    public Room execute(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("El nombre del jugador es obligatorio");
        }
        return service.createRoom(playerName.trim());
    }
}