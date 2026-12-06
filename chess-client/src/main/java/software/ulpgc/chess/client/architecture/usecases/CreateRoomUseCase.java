package software.ulpgc.chess.client.architecture.usecases;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.TimeControl;
import software.ulpgc.chess.client.architecture.ports.ChessServicePort;

public final class CreateRoomUseCase {
    private final ChessServicePort service;

    public CreateRoomUseCase(ChessServicePort service) {
        this.service = service;
    }

    public Room execute(String playerName) {
        return execute(playerName, TimeControl.FIVE_MINUTES);
    }

    public Room execute(String playerName, TimeControl timeControl) {
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("Debes introducir tu nombre de jugador");
        }
        return service.createRoom(playerName.trim(), timeControl);
    }
}