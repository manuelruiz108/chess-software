package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.CheckDetector;
import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;

public final class KingRule implements Rule {
    private final CheckDetector checkDetector;

    public KingRule() {
        this(null);
    }

    public KingRule(CheckDetector checkDetector) {
        this.checkDetector = checkDetector;
    }

    @Override
    public boolean test(Position position, Move move) {
        return position.pieceAt(move.from())
                .filter(piece -> piece.hasType(Piece.Type.KING))
                .map(piece -> isSingleStep(move) || isValidCastling(position, move, piece.color()))
                .orElse(true);
    }

    private boolean isSingleStep(Move move) {
        int fileDelta = Math.abs(move.from().fileDeltaTo(move.to()));
        int rankDelta = Math.abs(move.from().rankDeltaTo(move.to()));
        return fileDelta <= 1 && rankDelta <= 1;
    }

    private boolean isValidCastling(Position position, Move move, Color color) {
        int fileDelta = move.from().fileDeltaTo(move.to());
        Rank homeRank = color == Color.WHITE ? Rank.R1 : Rank.R8;
        boolean kingSide = fileDelta == 2;
        boolean queenSide = fileDelta == -2;
        if (checkDetector == null || (!kingSide && !queenSide) || move.from().rank() != homeRank || move.to().rank() != homeRank) {
            return false;
        }
        Square rookSquare = Square.of(kingSide ? File.H : File.A, homeRank);
        Square transitSquare = move.from().shift(kingSide ? 1 : -1, 0);
        return position.castlingRight().canCastle(color, kingSide)
                && hasUnmovedRook(position, rookSquare, color)
                && position.isClearBetween(move.from(), rookSquare)
                && !checkDetector.isInCheck(position.board(), color)
                && !checkDetector.isInCheck(position.board().move(Move.of(move.from(), transitSquare)), color);
    }

    private boolean hasUnmovedRook(Position position, Square rookSquare, Color color) {
        return position.pieceAt(rookSquare)
                .map(piece -> piece.hasType(Piece.Type.ROOK) && piece.isOwnedBy(color))
                .orElse(false);
    }
}