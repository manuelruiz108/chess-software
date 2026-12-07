package software.ulpgc.chess.client.infrastructure.adapters.ui;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public record MaterialSummary(String whiteCapturedText, String blackCapturedText) {
    private static final List<Piece.Type> DISPLAY_ORDER = List.of(
            Piece.Type.QUEEN,
            Piece.Type.ROOK,
            Piece.Type.BISHOP,
            Piece.Type.KNIGHT,
            Piece.Type.PAWN
    );

    public static MaterialSummary from(Board board, List<Move> moves) {
        Map<Piece.Type, Integer> whiteOnBoard = countPieces(board, Color.WHITE);
        Map<Piece.Type, Integer> blackOnBoard = countPieces(board, Color.BLACK);

        Map<Piece.Type, Integer> whiteTotalCreated = initialArmy();
        Map<Piece.Type, Integer> blackTotalCreated = initialArmy();
        applyPromotions(moves, whiteTotalCreated, blackTotalCreated);

        int whitePoints = materialPoints(whiteOnBoard);
        int blackPoints = materialPoints(blackOnBoard);
        int diff = whitePoints - blackPoints;

        String whiteCaptures = formatSide(blackTotalCreated, blackOnBoard, Color.BLACK, Math.max(0, diff));
        String blackCaptures = formatSide(whiteTotalCreated, whiteOnBoard, Color.WHITE, Math.max(0, -diff));
        return new MaterialSummary(whiteCaptures, blackCaptures);
    }

    private static Map<Piece.Type, Integer> initialArmy() {
        Map<Piece.Type, Integer> army = new EnumMap<>(Piece.Type.class);
        army.put(Piece.Type.QUEEN, 1);
        army.put(Piece.Type.ROOK, 2);
        army.put(Piece.Type.BISHOP, 2);
        army.put(Piece.Type.KNIGHT, 2);
        army.put(Piece.Type.PAWN, 8);
        return army;
    }

    private static Map<Piece.Type, Integer> countPieces(Board board, Color color) {
        Map<Piece.Type, Integer> counts = new EnumMap<>(Piece.Type.class);
        for (Piece.Type type : DISPLAY_ORDER) {
            counts.put(type, 0);
        }
        for (File file : File.values()) {
            for (Rank rank : Rank.values()) {
                board.pieceAt(Square.of(file, rank))
                        .filter(piece -> piece.color() == color && piece.type() != Piece.Type.KING)
                        .ifPresent(piece -> counts.merge(piece.type(), 1, Integer::sum));
            }
        }
        return counts;
    }

    private static void applyPromotions(
            List<Move> moves,
            Map<Piece.Type, Integer> whiteCreated,
            Map<Piece.Type, Integer> blackCreated) {
        for (int i = 0; i < moves.size(); i++) {
            Piece.Type promoted = moves.get(i).promotion();
            if (promoted == null) {
                continue;
            }
            Map<Piece.Type, Integer> targetArmy = (i % 2 == 0) ? whiteCreated : blackCreated;
            targetArmy.merge(Piece.Type.PAWN, -1, Integer::sum);
            targetArmy.merge(promoted, 1, Integer::sum);
        }
    }

    private static int materialPoints(Map<Piece.Type, Integer> counts) {
        int total = 0;
        for (Piece.Type type : DISPLAY_ORDER) {
            total += counts.getOrDefault(type, 0) * pieceValue(type);
        }
        return total;
    }

    private static int pieceValue(Piece.Type type) {
        return switch (type) {
            case PAWN -> 1;
            case KNIGHT, BISHOP -> 3;
            case ROOK -> 5;
            case QUEEN -> 9;
            case KING -> 0;
        };
    }

    private static String formatSide(
            Map<Piece.Type, Integer> totalCreated,
            Map<Piece.Type, Integer> onBoard,
            Color capturedColor,
            int advantage) {
        StringBuilder sb = new StringBuilder();
        for (Piece.Type type : DISPLAY_ORDER) {
            int capturedCount = Math.max(0, totalCreated.getOrDefault(type, 0) - onBoard.getOrDefault(type, 0));
            String glyph = glyphOf(capturedColor, type);
            for (int i = 0; i < capturedCount; i++) {
                sb.append(glyph);
            }
        }
        if (advantage > 0) {
            if (!sb.isEmpty()) {
                sb.append("  ");
            }
            sb.append("+").append(advantage);
        }
        return sb.isEmpty() ? "Sin capturas" : sb.toString();
    }

    private static String glyphOf(Color color, Piece.Type type) {
        return switch (color) {
            case WHITE -> switch (type) {
                case QUEEN -> "\u2655";
                case ROOK -> "\u2656";
                case BISHOP -> "\u2657";
                case KNIGHT -> "\u2658";
                case PAWN -> "\u2659";
                case KING -> "\u2654";
            };
            case BLACK -> switch (type) {
                case QUEEN -> "\u265B";
                case ROOK -> "\u265C";
                case BISHOP -> "\u265D";
                case KNIGHT -> "\u265E";
                case PAWN -> "\u265F";
                case KING -> "\u265A";
            };
        };
    }
}