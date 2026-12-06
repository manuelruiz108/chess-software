package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.model.Room;

public interface CreateRoomUseCase {
    Room execute(String hostPlayer);
}