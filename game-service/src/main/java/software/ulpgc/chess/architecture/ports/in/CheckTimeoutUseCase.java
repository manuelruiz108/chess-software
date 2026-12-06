package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.model.Game;

public interface CheckTimeoutUseCase {
    Game execute(String roomCode);
}