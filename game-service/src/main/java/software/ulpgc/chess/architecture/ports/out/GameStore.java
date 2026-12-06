package software.ulpgc.chess.architecture.ports.out;

import software.ulpgc.chess.architecture.model.Game;
import java.util.List;
import java.util.Optional;

public interface GameStore {
    void save(Game game);
    Optional<Game> load(String id);
    List<Game> loadAll();
}