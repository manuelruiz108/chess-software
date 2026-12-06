package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import java.util.Optional;

public record Position(Board board, Color turn, CastlingRight castlingRight, Square enPassantTarget) {
    public Position(Board board, Color turn, CastlingRight castlingRight) {
        this(board, turn, castlingRight, null);
    }

    public static Position initial() {
        return new Position(Board.standard(), Color.WHITE, CastlingRight.all(), null);
    }

    public Position advance(Move move) {
        return new Position(board.move(move), turn.opposite(), castlingRight.update(move), nextEnPassant(move));
    }

    public Optional<Square> enPassantSquare() {
        return Optional.ofNullable(enPassantTarget);
    }

    public Optional<Piece> pieceAt(Square square) {
        return board.pieceAt(square);
    }

    public boolean isClearBetween(Square from, Square to) {
        return board.isClearBetween(from, to);
    }

    private Square nextEnPassant(Move move) {
        int rankDelta = move.from().rankDeltaTo(move.to());
        boolean doublePawnPush = pieceAt(move.from())
                .map(piece -> piece.hasType(Piece.Type.PAWN) && Math.abs(rankDelta) == 2)
                .orElse(false);
        return doublePawnPush ? move.from().shift(0, rankDelta / 2) : null;
    }
}