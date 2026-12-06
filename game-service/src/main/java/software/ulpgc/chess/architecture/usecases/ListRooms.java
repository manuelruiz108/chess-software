package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.in.ListRoomsUseCase;
import software.ulpgc.chess.architecture.ports.out.RoomStore;
import java.util.List;

public final class ListRooms implements ListRoomsUseCase {
    private final RoomStore roomStore;

    public ListRooms(RoomStore roomStore) {
        this.roomStore = roomStore;
    }

    @Override
    public List<Room> execute() {
        return roomStore.loadAll().stream()
                .filter(room -> !room.isFull())
                .toList();
    }
}