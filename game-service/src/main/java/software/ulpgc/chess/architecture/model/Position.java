package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import java.util.Optional;
import java.util.stream.Collectors;

public record Position(
        Board board,
        Color turn,
        CastlingRight castlingRight,
        Square enPassantTarget,
        int halfMoveClock) {

    public Position(Board board, Color turn, CastlingRight castlingRight) {
        this(board, turn, castlingRight, null, 0);
    }

    public Position(Board board, Color turn, CastlingRight castlingRight, Square enPassantTarget) {
        this(board, turn, castlingRight, enPassantTarget, 0);
    }

    public static Position initial() {
        return new Position(Board.standard(), Color.WHITE, CastlingRight.all(), null, 0);
    }

    public Position advance(Move move) {
        return new Position(
                board.move(move),
                turn.opposite(),
                castlingRight.update(move),
                nextEnPassant(move),
                nextHalfMoveClock(move)
        );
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

    public String repetitionKey() {
        String piecesKey = Square.all().stream()
                .map(square -> pieceAt(square)
                        .map(p -> square.notation() + ":" + p.color().name() + "_" + p.type().name())
                        .orElse(""))
                .filter(entry -> !entry.isEmpty())
                .collect(Collectors.joining(","));
        String ep = enPassantSquare().map(Square::notation).orElse("-");
        return piecesKey + "|" + turn + "|" + castlingRight + "|" + ep;
    }

    private int nextHalfMoveClock(Move move) {
        boolean pawnMove = pieceAt(move.from()).map(piece -> piece.hasType(Piece.Type.PAWN)).orElse(false);
        boolean capture = pieceAt(move.to()).isPresent();
        return pawnMove || capture ? 0 : halfMoveClock + 1;
    }

    private Square nextEnPassant(Move move) {
        int rankDelta = move.from().rankDeltaTo(move.to());
        boolean doublePawnPush = pieceAt(move.from())
                .map(piece -> piece.hasType(Piece.Type.PAWN) && Math.abs(rankDelta) == 2)
                .orElse(false);
        return doublePawnPush ? move.from().shift(0, rankDelta / 2) : null;
    }
}