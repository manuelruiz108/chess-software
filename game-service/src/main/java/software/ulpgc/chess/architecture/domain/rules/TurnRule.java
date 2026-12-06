package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public final class TurnRule implements Rule {
    @Override
    public boolean test(Position position, Move move) {
        return position.pieceAt(move.from())
                .map(piece -> piece.isOwnedBy(position.turn()))
                .orElse(false);
    }
}