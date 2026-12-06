package software.ulpgc.chess.architecture.ports.out;

import software.ulpgc.chess.architecture.model.Room;
import java.util.List;
import java.util.Optional;

public interface RoomStore {
    void save(Room room);
    Optional<Room> load(String code);
    List<Room> loadAll();
}