package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import java.util.Optional;

public record Position(Board board, Color turn, CastlingRight castlingRight) {
    public static Position initial() {
        return new Position(Board.standard(), Color.WHITE, CastlingRight.all());
    }

    public Position advance(Move move) {
        return new Position(board.move(move), turn.opposite(), castlingRight);
    }

    public Optional<Piece> pieceAt(Square square) {
        return board.pieceAt(square);
    }

    public boolean isClearBetween(Square from, Square to) {
        return board.isClearBetween(from, to);
    }
}