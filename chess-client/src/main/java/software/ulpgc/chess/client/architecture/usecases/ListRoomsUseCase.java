package software.ulpgc.chess.client.architecture.usecases;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.client.architecture.ports.ChessServicePort;
import java.util.List;

public final class ListRoomsUseCase {
    private final ChessServicePort service;

    public ListRoomsUseCase(ChessServicePort service) {
        this.service = service;
    }

    public List<Room> execute() {
        return service.openRooms();
    }
}