package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;

public final class KingRule implements Rule {
    @Override
    public boolean test(Position position, Move move) {
        return position.pieceAt(move.from())
                .filter(piece -> piece.hasType(Piece.Type.KING))
                .map(piece -> isSingleStep(move))
                .orElse(true);
    }

    private boolean isSingleStep(Move move) {
        int fileDelta = Math.abs(move.from().fileDeltaTo(move.to()));
        int rankDelta = Math.abs(move.from().rankDeltaTo(move.to()));
        return fileDelta <= 1 && rankDelta <= 1;
    }
}