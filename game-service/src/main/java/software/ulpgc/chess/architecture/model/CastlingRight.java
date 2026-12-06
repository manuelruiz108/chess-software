package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;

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

    public boolean canCastle(Color color, boolean kingSide) {
        return color == Color.WHITE
                ? (kingSide ? whiteKingSide : whiteQueenSide)
                : (kingSide ? blackKingSide : blackQueenSide);
    }

    public CastlingRight update(Move move) {
        return revokeFor(move.from()).revokeFor(move.to());
    }

    private CastlingRight revokeFor(Square square) {
        if (square.equals(Square.of(File.E, Rank.R1))) return new CastlingRight(false, false, blackKingSide, blackQueenSide);
        if (square.equals(Square.of(File.H, Rank.R1))) return new CastlingRight(false, whiteQueenSide, blackKingSide, blackQueenSide);
        if (square.equals(Square.of(File.A, Rank.R1))) return new CastlingRight(whiteKingSide, false, blackKingSide, blackQueenSide);
        if (square.equals(Square.of(File.E, Rank.R8))) return new CastlingRight(whiteKingSide, whiteQueenSide, false, false);
        if (square.equals(Square.of(File.H, Rank.R8))) return new CastlingRight(whiteKingSide, whiteQueenSide, false, blackQueenSide);
        if (square.equals(Square.of(File.A, Rank.R8))) return new CastlingRight(whiteKingSide, whiteQueenSide, blackKingSide, false);
        return this;
    }
}