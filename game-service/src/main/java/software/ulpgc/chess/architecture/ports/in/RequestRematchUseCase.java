package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.model.Game;

public interface RequestRematchUseCase {
    Game execute(String roomCode, String player);
}