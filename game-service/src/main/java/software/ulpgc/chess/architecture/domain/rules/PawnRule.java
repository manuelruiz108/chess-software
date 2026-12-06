package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Rank;

public final class PawnRule implements Rule {
    @Override
    public boolean test(Position position, Move move) {
        return position.pieceAt(move.from())
                .filter(piece -> piece.hasType(Piece.Type.PAWN))
                .map(piece -> isValidPawnMove(position, move, piece))
                .orElse(true);
    }

    private boolean isValidPawnMove(Position position, Move move, Piece pawn) {
        int direction = pawn.color() == Color.WHITE ? 1 : -1;
        int fileDelta = move.from().fileDeltaTo(move.to());
        int rankDelta = move.from().rankDeltaTo(move.to());
        return isSingleAdvance(position, move, fileDelta, rankDelta, direction)
                || isDoubleAdvance(position, move, pawn, fileDelta, rankDelta, direction)
                || isDiagonalCapture(position, move, pawn, fileDelta, rankDelta, direction);
    }

    private boolean isSingleAdvance(Position position, Move move, int fileDelta, int rankDelta, int direction) {
        return fileDelta == 0 && rankDelta == direction && position.pieceAt(move.to()).isEmpty();
    }

    private boolean isDoubleAdvance(Position position, Move move, Piece pawn, int fileDelta, int rankDelta, int direction) {
        Rank startRank = pawn.color() == Color.WHITE ? Rank.R2 : Rank.R7;
        return fileDelta == 0
                && rankDelta == 2 * direction
                && move.from().rank() == startRank
                && position.isClearBetween(move.from(), move.to())
                && position.pieceAt(move.to()).isEmpty();
    }

    private boolean isDiagonalCapture(Position position, Move move, Piece pawn, int fileDelta, int rankDelta, int direction) {
        if (Math.abs(fileDelta) != 1 || rankDelta != direction) {
            return false;
        }
        boolean normalCapture = position.pieceAt(move.to())
                .map(target -> !target.isOwnedBy(pawn.color()))
                .orElse(false);
        boolean enPassantCapture = position.enPassantSquare()
                .map(move.to()::equals)
                .orElse(false);
        return normalCapture || enPassantCapture;
    }
}