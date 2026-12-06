package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.in.GetGameUseCase;
import software.ulpgc.chess.architecture.ports.out.GameStore;
import java.util.NoSuchElementException;

public final class GetGame implements GetGameUseCase {
    private final GameStore gameStore;

    public GetGame(GameStore gameStore) {
        this.gameStore = gameStore;
    }

    @Override
    public Game execute(String gameId) {
        return gameStore.load(gameId)
                .orElseThrow(() -> new NoSuchElementException("Game not found"));
    }
}