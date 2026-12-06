package software.ulpgc.chess.client.architecture.usecases;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.client.architecture.ports.ChessServicePort;

public final class JoinRoomUseCase {
    private final ChessServicePort service;

    public JoinRoomUseCase(ChessServicePort service) {
        this.service = service;
    }

    public Room execute(String roomCode, String playerName) {
        if (roomCode == null || roomCode.isBlank() || playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("El código de sala y el jugador son obligatorios");
        }
        return service.joinRoom(roomCode.trim().toUpperCase(), playerName.trim());
    }
}