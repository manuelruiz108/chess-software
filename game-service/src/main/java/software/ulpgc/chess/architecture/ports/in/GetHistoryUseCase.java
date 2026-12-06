package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.model.Game;
import java.util.List;

public interface GetHistoryUseCase {
    List<Game> execute();
}