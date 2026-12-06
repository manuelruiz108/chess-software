package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import java.util.List;

public final class AlgebraicNotation {
    private AlgebraicNotation() {
    }

    public static String format(
            Position position,
            Move move,
            MoveValidator validator,
            boolean inCheck,
            boolean checkmate) {
        Piece moving = position.pieceAt(move.from()).orElseThrow();
        String base = isCastling(moving, move)
                ? castlingText(move)
                : standardText(position, move, moving, validator);
        return base + suffix(inCheck, checkmate);
    }

    private static boolean isCastling(Piece moving, Move move) {
        return moving.isKing() && Math.abs(move.from().fileDeltaTo(move.to())) == 2;
    }

    private static String castlingText(Move move) {
        return move.from().fileDeltaTo(move.to()) > 0 ? "O-O" : "O-O-O";
    }

    private static String standardText(Position position, Move move, Piece moving, MoveValidator validator) {
        boolean capture = isCapture(position, move, moving);
        String pieceSymbol = pieceLetter(moving.type());
        String disambiguation = disambiguate(position, move, moving, validator);
        String capturePrefix = moving.hasType(Piece.Type.PAWN) && capture
                ? move.from().file().name().toLowerCase()
                : "";
        String promotionSuffix = move.promotion() != null ? "=" + pieceLetter(move.promotion()) : "";
        return pieceSymbol + disambiguation + capturePrefix + (capture ? "x" : "") + move.to().notation() + promotionSuffix;
    }

    private static boolean isCapture(Position position, Move move, Piece moving) {
        return position.pieceAt(move.to()).isPresent()
                || (moving.hasType(Piece.Type.PAWN) && move.from().fileDeltaTo(move.to()) != 0);
    }

    private static String disambiguate(Position position, Move move, Piece moving, MoveValidator validator) {
        if (moving.hasType(Piece.Type.PAWN) || moving.isKing()) {
            return "";
        }
        List<Square> rivals = position.board().squaresOf(moving.color()).stream()
                .filter(square -> !square.equals(move.from()))
                .filter(square -> position.pieceAt(square).map(p -> p.hasType(moving.type())).orElse(false))
                .filter(square -> validator.isValid(position, Move.of(square, move.to())))
                .toList();
        if (rivals.isEmpty()) {
            return "";
        }
        boolean sameFile = rivals.stream().anyMatch(square -> square.file() == move.from().file());
        boolean sameRank = rivals.stream().anyMatch(square -> square.rank() == move.from().rank());
        if (!sameFile) {
            return move.from().file().name().toLowerCase();
        }
        if (!sameRank) {
            return String.valueOf(move.from().rank().ordinal() + 1);
        }
        return move.from().notation();
    }

    private static String pieceLetter(Piece.Type type) {
        return switch (type) {
            case KING -> "K";
            case QUEEN -> "Q";
            case ROOK -> "R";
            case BISHOP -> "B";
            case KNIGHT -> "N";
            case PAWN -> "";
        };
    }

    private static String suffix(boolean inCheck, boolean checkmate) {
        if (checkmate) return "#";
        return inCheck ? "+" : "";
    }
}