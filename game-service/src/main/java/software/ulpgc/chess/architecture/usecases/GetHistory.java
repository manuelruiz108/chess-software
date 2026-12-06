package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.in.GetHistoryUseCase;
import software.ulpgc.chess.architecture.ports.out.GameStore;
import java.util.List;

public final class GetHistory implements GetHistoryUseCase {
    private final GameStore gameStore;

    public GetHistory(GameStore gameStore) {
        this.gameStore = gameStore;
    }

    @Override
    public List<Game> execute() {
        return gameStore.loadAll();
    }
}