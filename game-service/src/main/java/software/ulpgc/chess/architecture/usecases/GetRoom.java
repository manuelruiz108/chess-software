package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.in.GetRoomUseCase;
import software.ulpgc.chess.architecture.ports.out.RoomStore;
import java.util.NoSuchElementException;

public final class GetRoom implements GetRoomUseCase {
    private final RoomStore roomStore;

    public GetRoom(RoomStore roomStore) {
        this.roomStore = roomStore;
    }

    @Override
    public Room execute(String roomCode) {
        String normalized = roomCode == null ? "" : roomCode.trim().toUpperCase();
        return roomStore.load(normalized)
                .orElseThrow(() -> new NoSuchElementException("Room not found"));
    }
}