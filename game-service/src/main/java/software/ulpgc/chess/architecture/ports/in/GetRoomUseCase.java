package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.model.Room;

public interface GetRoomUseCase {
    Room execute(String roomCode);
}