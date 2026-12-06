package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.model.Room;

public interface JoinRoomUseCase {
    Room execute(String roomCode, String guestPlayer);
}