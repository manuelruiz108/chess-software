package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.in.JoinRoomUseCase;
import software.ulpgc.chess.architecture.ports.out.RoomNotifier;
import software.ulpgc.chess.architecture.ports.out.RoomStore;
import java.util.NoSuchElementException;

public final class JoinRoom implements JoinRoomUseCase {
    private final RoomStore roomStore;
    private final RoomNotifier notifier;

    public JoinRoom(RoomStore roomStore, RoomNotifier notifier) {
        this.roomStore = roomStore;
        this.notifier = notifier;
    }

    @Override
    public Room execute(String roomCode, String guestPlayer) {
        Room updated = roomStore.load(normalize(roomCode))
                .orElseThrow(() -> new NoSuchElementException("Room not found"))
                .join(guestPlayer == null ? null : guestPlayer.trim());
        roomStore.save(updated);
        notifier.notifyRoomReady(updated);
        return updated;
    }

    private String normalize(String code) {
        return code == null ? "" : code.trim().toUpperCase();
    }
}