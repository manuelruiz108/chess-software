package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;
import java.util.Optional;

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
        StringBuilder sb = new StringBuilder(80);
        for (Rank rank : Rank.values()) {
            for (File file : File.values()) {
                Square sq = Square.of(file, rank);
                sb.append(pieceAt(sq).map(this::pieceCode).orElse('.'));
            }
        }
        sb.append('|').append(turn == Color.WHITE ? 'W' : 'B')
                .append('|').append(castlingRight.whiteKingSide() ? 'K' : '-')
                .append(castlingRight.whiteQueenSide() ? 'Q' : '-')
                .append(castlingRight.blackKingSide() ? 'k' : '-')
                .append(castlingRight.blackQueenSide() ? 'q' : '-')
                .append('|').append(enPassantSquare().map(Square::notation).orElse("-"));
        return sb.toString();
    }

    private char pieceCode(Piece piece) {
        char code = switch (piece.type()) {
            case KING -> 'K';
            case QUEEN -> 'Q';
            case ROOK -> 'R';
            case BISHOP -> 'B';
            case KNIGHT -> 'N';
            case PAWN -> 'P';
        };
        return piece.color() == Color.WHITE ? code : Character.toLowerCase(code);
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