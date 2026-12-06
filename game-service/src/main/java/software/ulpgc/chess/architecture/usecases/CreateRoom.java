package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.in.CreateRoomUseCase;
import software.ulpgc.chess.architecture.ports.out.GameStore;
import software.ulpgc.chess.architecture.ports.out.RoomStore;
import java.util.UUID;
import java.util.function.Supplier;

public final class CreateRoom implements CreateRoomUseCase {
    private final RoomStore roomStore;
    private final GameStore gameStore;
    private final Supplier<String> codeGenerator;

    public CreateRoom(RoomStore roomStore, GameStore gameStore, Supplier<String> codeGenerator) {
        this.roomStore = roomStore;
        this.gameStore = gameStore;
        this.codeGenerator = codeGenerator;
    }

    @Override
    public Room execute(String hostPlayer) {
        validatePlayer(hostPlayer);
        Game game = Game.create(UUID.randomUUID().toString());
        Room room = Room.open(codeGenerator.get(), game.id(), hostPlayer.trim());
        gameStore.save(game);
        roomStore.save(room);
        return room;
    }

    private void validatePlayer(String player) {
        if (player == null || player.isBlank()) {
            throw new IllegalArgumentException("Player name is required");
        }
    }
}