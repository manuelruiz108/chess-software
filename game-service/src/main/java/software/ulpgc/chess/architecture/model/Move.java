package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;

public record Move(Square from, Square to, Piece.Type promotion, String san) {
    public Move(Square from, Square to) {
        this(from, to, null, from.notation() + "-" + to.notation());
    }

    public static Move of(Square from, Square to) {
        return new Move(from, to);
    }

    public static Move of(Square from, Square to, Piece.Type promotion) {
        return new Move(from, to, promotion, from.notation() + "-" + to.notation());
    }

    public static Move parse(String from, String to) {
        return new Move(Square.from(from), Square.from(to));
    }

    public static Move parse(String from, String to, String promotion) {
        Piece.Type type = promotion == null || promotion.isBlank()
                ? null
                : Piece.Type.valueOf(promotion.trim().toUpperCase());
        return new Move(Square.from(from), Square.from(to), type, from + "-" + to);
    }

    public Move withSan(String notation) {
        return new Move(from, to, promotion, notation);
    }
}