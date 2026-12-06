package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.CheckDetector;
import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public final class KingSafetyRule implements Rule {
    private final CheckDetector checkDetector;

    public KingSafetyRule(CheckDetector checkDetector) {
        this.checkDetector = checkDetector;
    }

    @Override
    public boolean test(Position position, Move move) {
        Board simulated = position.board().move(move);
        return !checkDetector.isInCheck(simulated, position.turn());
    }
}