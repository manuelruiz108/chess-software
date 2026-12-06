package software.ulpgc.chess.architecture.ports.out;

import software.ulpgc.chess.architecture.model.Game;
import java.util.List;

public interface GameSerializer {
    String serialize(Game game);
    String serializeGames(List<Game> games);
}