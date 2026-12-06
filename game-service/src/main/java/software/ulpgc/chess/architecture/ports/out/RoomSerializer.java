package software.ulpgc.chess.architecture.ports.out;

import software.ulpgc.chess.architecture.model.Room;
import java.util.List;

public interface RoomSerializer {
    String serialize(Room room);
    String serializeRooms(List<Room> rooms);
}