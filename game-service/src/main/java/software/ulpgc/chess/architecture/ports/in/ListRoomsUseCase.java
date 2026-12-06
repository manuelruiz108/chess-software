package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.model.Room;
import java.util.List;

public interface ListRoomsUseCase {
    List<Room> execute();
}