package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

@FunctionalInterface
public interface Rule {
    boolean test(Position position, Move move);
}