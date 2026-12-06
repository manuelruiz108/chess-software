package software.ulpgc.chess.architecture.model.board;

public record Piece(Type type, Color color) {
    public enum Type {
        PAWN, ROOK, KNIGHT, BISHOP, QUEEN, KING
    }

    public static Piece of(Type type, Color color) {
        return new Piece(type, color);
    }

    public boolean isOwnedBy(Color owner) {
        return color == owner;
    }

    public boolean hasType(Type expected) {
        return type == expected;
    }

    public boolean isKing() {
        return type == Type.KING;
    }
}