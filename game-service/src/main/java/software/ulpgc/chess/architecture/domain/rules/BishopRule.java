package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;

public final class BishopRule implements Rule {
    @Override
    public boolean test(Position position, Move move) {
        return position.pieceAt(move.from())
                .filter(piece -> piece.hasType(Piece.Type.BISHOP))
                .map(piece -> isDiagonalAndClear(position, move))
                .orElse(true);
    }

    private boolean isDiagonalAndClear(Position position, Move move) {
        int fileDelta = Math.abs(move.from().fileDeltaTo(move.to()));
        int rankDelta = Math.abs(move.from().rankDeltaTo(move.to()));
        return fileDelta == rankDelta && position.isClearBetween(move.from(), move.to());
    }
}