package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import java.util.List;
import java.util.Optional;

public final class DrawDetector {
    private DrawDetector() {
    }

    public static Optional<Game.DrawReason> detect(Position position, List<String> positionHistory, boolean stalemate) {
        if (stalemate) {
            return Optional.of(Game.DrawReason.STALEMATE);
        }
        if (isInsufficientMaterial(position.board())) {
            return Optional.of(Game.DrawReason.INSUFFICIENT_MATERIAL);
        }
        if (isThreefoldRepetition(positionHistory, position)) {
            return Optional.of(Game.DrawReason.THREEFOLD_REPETITION);
        }
        if (position.halfMoveClock() >= 100) {
            return Optional.of(Game.DrawReason.FIFTY_MOVE_RULE);
        }
        return Optional.empty();
    }

    public static boolean isInsufficientMaterial(Board board) {
        List<Square> nonKingSquares = board.asMap().keySet().stream()
                .filter(square -> !board.pieceAt(square).map(Piece::isKing).orElse(true))
                .toList();
        if (nonKingSquares.isEmpty()) {
            return true;
        }
        if (nonKingSquares.size() == 1) {
            Piece.Type type = board.pieceAt(nonKingSquares.get(0)).orElseThrow().type();
            return type == Piece.Type.BISHOP || type == Piece.Type.KNIGHT;
        }
        if (nonKingSquares.size() == 2) {
            return areOppositeBishopsOnSameColor(board, nonKingSquares.get(0), nonKingSquares.get(1));
        }
        return false;
    }

    private static boolean areOppositeBishopsOnSameColor(Board board, Square first, Square second) {
        Piece p1 = board.pieceAt(first).orElseThrow();
        Piece p2 = board.pieceAt(second).orElseThrow();
        if (!p1.hasType(Piece.Type.BISHOP) || !p2.hasType(Piece.Type.BISHOP) || p1.color() == p2.color()) {
            return false;
        }
        return isLightSquare(first) == isLightSquare(second);
    }

    private static boolean isLightSquare(Square square) {
        return (square.file().ordinal() + square.rank().ordinal()) % 2 != 0;
    }

    private static boolean isThreefoldRepetition(List<String> history, Position current) {
        String key = current.repetitionKey();
        return history.stream().filter(key::equals).count() >= 3;
    }
}