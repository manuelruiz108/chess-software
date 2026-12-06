package software.ulpgc.chess.architecture.ports.out;

import software.ulpgc.chess.architecture.model.Game;

public interface GameDeserializer {
    Game deserialize(String raw);
}