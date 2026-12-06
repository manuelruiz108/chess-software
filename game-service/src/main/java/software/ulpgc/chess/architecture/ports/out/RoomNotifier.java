package software.ulpgc.chess.architecture.ports.out;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Room;

public interface RoomNotifier {
    void notifyRoomReady(Room room);
    void notifyGameUpdated(String roomCode, Game game);
}