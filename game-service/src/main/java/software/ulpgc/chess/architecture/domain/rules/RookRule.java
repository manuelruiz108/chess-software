package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;

public final class RookRule implements Rule {
    @Override
    public boolean test(Position position, Move move) {
        return position.pieceAt(move.from())
                .filter(piece -> piece.hasType(Piece.Type.ROOK))
                .map(piece -> isStraightAndClear(position, move))
                .orElse(true);
    }

    private boolean isStraightAndClear(Position position, Move move) {
        int fileDelta = move.from().fileDeltaTo(move.to());
        int rankDelta = move.from().rankDeltaTo(move.to());
        return (fileDelta == 0 || rankDelta == 0) && position.isClearBetween(move.from(), move.to());
    }
}