package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;

public final class Board {
    private final Map<Square, Piece> pieces;

    private Board(Map<Square, Piece> pieces) {
        this.pieces = Collections.unmodifiableMap(pieces);
    }

    public static Board empty() {
        return new Board(Map.of());
    }

    public static Board of(Map<Square, Piece> pieces) {
        return new Board(new HashMap<>(pieces));
    }

    public static Board standard() {
        return empty()
                .withMajorPieces(Rank.R1, Color.WHITE)
                .withPawns(Rank.R2, Color.WHITE)
                .withPawns(Rank.R7, Color.BLACK)
                .withMajorPieces(Rank.R8, Color.BLACK);
    }

    public Board put(Square square, Piece piece) {
        Map<Square, Piece> next = new HashMap<>(pieces);
        next.put(square, piece);
        return new Board(next);
    }

    public Board remove(Square square) {
        Map<Square, Piece> next = new HashMap<>(pieces);
        next.remove(square);
        return new Board(next);
    }

    public Board move(Move move) {
        Piece moving = pieceAt(move.from())
                .orElseThrow(() -> new IllegalArgumentException("Empty origin square"));
        Board base = isEnPassantMove(moving, move)
                ? remove(Square.of(move.to().file(), move.from().rank()))
                : this;
        Piece placed = resolvePlacedPiece(moving, move);
        Board moved = base.remove(move.from()).put(move.to(), placed);
        return isCastlingMove(moving, move) ? moveCastlingRook(moved, move) : moved;
    }

    private Piece resolvePlacedPiece(Piece moving, Move move) {
        if (!moving.hasType(Piece.Type.PAWN) || move.promotion() == null) {
            return moving;
        }
        return Piece.of(move.promotion(), moving.color());
    }

    private boolean isEnPassantMove(Piece moving, Move move) {
        return moving.hasType(Piece.Type.PAWN)
                && move.from().fileDeltaTo(move.to()) != 0
                && pieceAt(move.to()).isEmpty();
    }

    private boolean isCastlingMove(Piece moving, Move move) {
        return moving.isKing() && Math.abs(move.from().fileDeltaTo(move.to())) == 2;
    }

    private Board moveCastlingRook(Board board, Move kingMove) {
        boolean kingSide = kingMove.from().fileDeltaTo(kingMove.to()) > 0;
        Rank rank = kingMove.from().rank();
        Square rookFrom = Square.of(kingSide ? File.H : File.A, rank);
        Square rookTo = Square.of(kingSide ? File.F : File.D, rank);
        return board.move(Move.of(rookFrom, rookTo));
    }
    public Optional<Piece> pieceAt(Square square) {
        return Optional.ofNullable(pieces.get(square));
    }

    public Optional<Square> findKing(Color color) {
        return pieces.entrySet().stream()
                .filter(entry -> entry.getValue().isOwnedBy(color) && entry.getValue().isKing())
                .map(Map.Entry::getKey)
                .findFirst();
    }

    public List<Square> squaresOf(Color color) {
        return pieces.entrySet().stream()
                .filter(entry -> entry.getValue().isOwnedBy(color))
                .map(Map.Entry::getKey)
                .toList();
    }

    public boolean isClearBetween(Square from, Square to) {
        int fileStep = Integer.compare(from.fileDeltaTo(to), 0);
        int rankStep = Integer.compare(from.rankDeltaTo(to), 0);
        int steps = Math.max(Math.abs(from.fileDeltaTo(to)), Math.abs(from.rankDeltaTo(to)));
        return IntStream.range(1, steps)
                .mapToObj(step -> from.shift(fileStep * step, rankStep * step))
                .allMatch(square -> pieceAt(square).isEmpty());
    }

    public Map<Square, Piece> asMap() {
        return pieces;
    }

    private Board withPawns(Rank rank, Color color) {
        Board current = this;
        for (File file : File.values()) {
            current = current.put(Square.of(file, rank), Piece.of(Piece.Type.PAWN, color));
        }
        return current;
    }

    private Board withMajorPieces(Rank rank, Color color) {
        Piece.Type[] layout = {
                Piece.Type.ROOK, Piece.Type.KNIGHT, Piece.Type.BISHOP, Piece.Type.QUEEN,
                Piece.Type.KING, Piece.Type.BISHOP, Piece.Type.KNIGHT, Piece.Type.ROOK
        };
        Board current = this;
        for (File file : File.values()) {
            current = current.put(Square.of(file, rank), Piece.of(layout[file.ordinal()], color));
        }
        return current;
    }
}