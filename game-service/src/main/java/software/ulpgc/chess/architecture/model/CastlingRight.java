package software.ulpgc.chess.architecture.model;

public record CastlingRight(
        boolean whiteKingSide,
        boolean whiteQueenSide,
        boolean blackKingSide,
        boolean blackQueenSide) {

    public static CastlingRight all() {
        return new CastlingRight(true, true, true, true);
    }

    public static CastlingRight none() {
        return new CastlingRight(false, false, false, false);
    }
}