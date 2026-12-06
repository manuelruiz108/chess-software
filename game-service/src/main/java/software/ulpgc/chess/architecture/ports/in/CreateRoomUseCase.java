package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.TimeControl;

public interface CreateRoomUseCase {
    Room execute(String playerName, TimeControl timeControl);

    default Room execute(String playerName) {
        return execute(playerName, TimeControl.FIVE_MINUTES);
    }
}