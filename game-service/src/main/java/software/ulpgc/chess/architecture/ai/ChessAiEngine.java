package software.ulpgc.chess.client.architecture.ai;

import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

public final class ChessAiEngine {
    private static final int MATE_SCORE = 90_000;
    private static final int INF = 1_000_000;

    private static final int[] PAWN_PST = {
            0,  0,  0,  0,  0,  0,  0,  0,
            50, 50, 50, 50, 50, 50, 50, 50,
            10, 10, 20, 30, 30, 20, 10, 10,
            5,  5, 10, 25, 25, 10,  5,  5,
            0,  0,  0, 22, 22,  0,  0,  0,
            5, -5,-10,  0,  0,-10, -5,  5,
            5, 10, 10,-22,-22, 10, 10,  5,
            0,  0,  0,  0,  0,  0,  0,  0
    };

    private static final int[] KNIGHT_PST = {
            -50,-40,-30,-30,-30,-30,-40,-50,
            -40,-20,  0,  0,  0,  0,-20,-40,
            -30,  0, 10, 15, 15, 10,  0,-30,
            -30,  5, 15, 20, 20, 15,  5,-30,
            -30,  0, 15, 20, 20, 15,  0,-30,
            -30,  5, 10, 15, 15, 10,  5,-30,
            -40,-20,  0,  5,  5,  0,-20,-40,
            -50,-40,-30,-30,-30,-30,-40,-50
    };

    private static final int[] BISHOP_PST = {
            -20,-10,-10,-10,-10,-10,-10,-20,
            -10,  0,  0,  0,  0,  0,  0,-10,
            -10,  0,  5, 10, 10,  5,  0,-10,
            -10,  5,  5, 10, 10,  5,  5,-10,
            -10,  0, 10, 10, 10, 10,  0,-10,
            -10, 10, 10, 10, 10, 10, 10,-10,
            -10,  5,  0,  0,  0,  0,  5,-10,
            -20,-10,-10,-10,-10,-10,-10,-20
    };

    private static final int[] ROOK_PST = {
            0,  0,  0,  0,  0,  0,  0,  0,
            5, 10, 10, 10, 10, 10, 10,  5,
            -5,  0,  0,  0,  0,  0,  0, -5,
            -5,  0,  0,  0,  0,  0,  0, -5,
            -5,  0,  0,  0,  0,  0,  0, -5,
            -5,  0,  0,  0,  0,  0,  0, -5,
            -5,  0,  0,  0,  0,  0,  0, -5,
            0,  0,  0,  5,  5,  0,  0,  0
    };

    private static final int[] QUEEN_PST = {
            -20,-10,-10, -5, -5,-10,-10,-20,
            -10,  0,  0,  0,  0,  0,  0,-10,
            -10,  0,  5,  5,  5,  5,  0,-10,
            -5,  0,  5,  5,  5,  5,  0, -5,
            0,  0,  5,  5,  5,  5,  0, -5,
            -10,  5,  5,  5,  5,  5,  0,-10,
            -10,  0,  5,  0,  0,  0,  0,-10,
            -20,-10,-10, -5, -5,-10,-10,-20
    };

    private static final int[] KING_PST = {
            -30,-40,-40,-50,-50,-40,-40,-30,
            -30,-40,-40,-50,-50,-40,-40,-30,
            -30,-40,-40,-50,-50,-40,-40,-30,
            -30,-40,-40,-50,-50,-40,-40,-30,
            -20,-30,-30,-40,-40,-30,-30,-20,
            -10,-20,-20,-20,-20,-20,-20,-10,
            20, 20,  0,  0,  0,  0, 20, 20,
            20, 30, 10,  0,  0, 10, 30, 20
    };

    private record ScoredMove(Move move, int score) {
    }

    private final MoveValidator validator;

    public ChessAiEngine() {
        this(MoveValidator.defaultRules());
    }

    public ChessAiEngine(MoveValidator validator) {
        this.validator = validator;
    }

    public Optional<Move> chooseMove(Position position, AiDifficulty difficulty) {
        List<Move> legalMoves = generateOrderedLegalMoves(position);
        if (legalMoves.isEmpty()) {
            return Optional.empty();
        }
        boolean maximizing = position.turn() == Color.WHITE;
        int depth = difficulty.searchDepth();
        List<ScoredMove> evaluated = new ArrayList<>();
        int bestScore = maximizing ? -INF : INF;

        for (Move move : legalMoves) {
            Position next = position.advance(move);
            int score = minimax(next, depth - 1, -INF, INF, !maximizing);
            evaluated.add(new ScoredMove(move, score));
            if (maximizing && score > bestScore) {
                bestScore = score;
            } else if (!maximizing && score < bestScore) {
                bestScore = score;
            }
        }

        int finalBest = bestScore;
        int tolerance = difficulty.randomnessWindow();
        List<Move> candidates = evaluated.stream()
                .filter(entry -> Math.abs(entry.score() - finalBest) <= tolerance)
                .map(ScoredMove::move)
                .toList();
        if (candidates.isEmpty()) {
            return Optional.of(evaluated.get(0).move());
        }
        return Optional.of(candidates.get(ThreadLocalRandom.current().nextInt(candidates.size())));
    }

    public int evaluatePosition(Position position) {
        return evaluate(position);
    }

    private int minimax(Position position, int depth, int alpha, int beta, boolean maximizing) {
        List<Move> legalMoves = generateOrderedLegalMoves(position);
        if (legalMoves.isEmpty()) {
            if (validator.isInCheck(position)) {
                return maximizing ? (-MATE_SCORE - depth * 100) : (MATE_SCORE + depth * 100);
            }
            return 0;
        }
        if (depth <= 0) {
            return evaluate(position);
        }

        if (maximizing) {
            int maxEval = -INF;
            for (Move move : legalMoves) {
                int eval = minimax(position.advance(move), depth - 1, alpha, beta, false);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) {
                    break;
                }
            }
            return maxEval;
        } else {
            int minEval = INF;
            for (Move move : legalMoves) {
                int eval = minimax(position.advance(move), depth - 1, alpha, beta, true);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) {
                    break;
                }
            }
            return minEval;
        }
    }

    private List<Move> generateOrderedLegalMoves(Position position) {
        List<Move> moves = new ArrayList<>();
        Color turn = position.turn();
        Rank promotionRank = turn == Color.WHITE ? Rank.R8 : Rank.R1;

        for (File fromFile : File.values()) {
            for (Rank fromRank : Rank.values()) {
                Square from = Square.of(fromFile, fromRank);
                Optional<Piece> pieceOpt = position.pieceAt(from);
                if (pieceOpt.isEmpty() || pieceOpt.get().color() != turn) {
                    continue;
                }
                Piece piece = pieceOpt.get();
                for (File toFile : File.values()) {
                    for (Rank toRank : Rank.values()) {
                        Square to = Square.of(toFile, toRank);
                        if (from.equals(to)) {
                            continue;
                        }
                        if (piece.hasType(Piece.Type.PAWN) && toRank == promotionRank) {
                            Move queenPromo = Move.parse(from.notation(), to.notation(), Piece.Type.QUEEN.name());
                            if (validator.isValid(position, queenPromo)) {
                                moves.add(queenPromo);
                                moves.add(Move.parse(from.notation(), to.notation(), Piece.Type.KNIGHT.name()));
                            }
                        } else {
                            Move candidate = Move.parse(from.notation(), to.notation(), null);
                            if (validator.isValid(position, candidate)) {
                                moves.add(candidate);
                            }
                        }
                    }
                }
            }
        }
        moves.sort(Comparator.comparingInt((Move m) -> moveOrderPriority(position, m)).reversed());
        return moves;
    }

    private int moveOrderPriority(Position position, Move move) {
        int priority = 0;
        Optional<Piece> captured = position.pieceAt(move.to());
        if (captured.isPresent()) {
            int attackerVal = position.pieceAt(move.from()).map(p -> pieceValue(p.type())).orElse(100);
            priority += 10 * pieceValue(captured.get().type()) - attackerVal;
        }
        if (move.promotion() != null) {
            priority += pieceValue(move.promotion());
        }
        int f = move.to().file().ordinal();
        int r = move.to().rank().ordinal();
        if (f >= 2 && f <= 5 && r >= 2 && r <= 5) {
            priority += 15;
        }
        return priority;
    }

    private int evaluate(Position position) {
        Board board = position.board();
        int score = 0;
        for (File file : File.values()) {
            for (Rank rank : Rank.values()) {
                Square sq = Square.of(file, rank);
                Optional<Piece> pieceOpt = board.pieceAt(sq);
                if (pieceOpt.isEmpty()) {
                    continue;
                }
                Piece piece = pieceOpt.get();
                int value = pieceValue(piece.type()) + positionalBonus(piece, file.ordinal(), rank.ordinal());
                score += piece.color() == Color.WHITE ? value : -value;
            }
        }
        return score;
    }

    private int pieceValue(Piece.Type type) {
        return switch (type) {
            case PAWN -> 100;
            case KNIGHT -> 320;
            case BISHOP -> 330;
            case ROOK -> 500;
            case QUEEN -> 900;
            case KING -> 20_000;
        };
    }

    private int positionalBonus(Piece piece, int fileIdx, int rankIdx) {
        int tableRow = piece.color() == Color.WHITE ? (7 - rankIdx) : rankIdx;
        int index = tableRow * 8 + fileIdx;
        return switch (piece.type()) {
            case PAWN -> PAWN_PST[index];
            case KNIGHT -> KNIGHT_PST[index];
            case BISHOP -> BISHOP_PST[index];
            case ROOK -> ROOK_PST[index];
            case QUEEN -> QUEEN_PST[index];
            case KING -> KING_PST[index];
        };
    }
}