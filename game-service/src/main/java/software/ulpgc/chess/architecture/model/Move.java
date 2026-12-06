package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Square;

public record Move(Square from, Square to, String san) {
    public Move(Square from, Square to) {
        this(from, to, from.notation() + "-" + to.notation());
    }

    public static Move of(Square from, Square to) {
        return new Move(from, to);
    }

    public static Move parse(String from, String to) {
        return new Move(Square.from(from), Square.from(to));
    }

    public Move withSan(String notation) {
        return new Move(from, to, notation);
    }
}