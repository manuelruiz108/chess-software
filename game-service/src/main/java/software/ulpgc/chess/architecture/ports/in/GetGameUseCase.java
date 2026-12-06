package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.model.Game;

public interface GetGameUseCase {
    Game execute(String gameId);
}