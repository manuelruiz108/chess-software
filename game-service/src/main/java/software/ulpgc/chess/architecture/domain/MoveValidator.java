package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.rules.BishopRule;
import software.ulpgc.chess.architecture.domain.rules.KingRule;
import software.ulpgc.chess.architecture.domain.rules.KingSafetyRule;
import software.ulpgc.chess.architecture.domain.rules.KnightRule;
import software.ulpgc.chess.architecture.domain.rules.OccupancyRule;
import software.ulpgc.chess.architecture.domain.rules.PawnRule;
import software.ulpgc.chess.architecture.domain.rules.QueenRule;
import software.ulpgc.chess.architecture.domain.rules.RookRule;
import software.ulpgc.chess.architecture.domain.rules.TurnRule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;
import java.util.List;
import java.util.stream.Stream;

public final class MoveValidator {
    private final List<Rule> rules;
    private final CheckDetector checkDetector;

    private MoveValidator(List<Rule> rules, CheckDetector checkDetector) {
        this.rules = List.copyOf(rules);
        this.checkDetector = checkDetector;
    }

    public static MoveValidator of(Rule... rules) {
        List<Rule> list = List.of(rules);
        return new MoveValidator(list, new CheckDetector(list));
    }

    public static MoveValidator defaultRules() {
        CheckDetector detector = new CheckDetector(attackRules());
        List<Rule> fullRules = List.of(
                new TurnRule(),
                new OccupancyRule(),
                new PawnRule(),
                new RookRule(),
                new KnightRule(),
                new BishopRule(),
                new QueenRule(),
                new KingRule(detector),
                new KingSafetyRule(detector)
        );
        return new MoveValidator(fullRules, detector);
    }

    private static List<Rule> attackRules() {
        return List.of(
                new TurnRule(),
                new PawnRule(),
                new RookRule(),
                new KnightRule(),
                new BishopRule(),
                new QueenRule(),
                new KingRule()
        );
    }

    public boolean isValid(Position position, Move move) {
        return !move.from().equals(move.to())
                && isPromotionAllowed(position, move)
                && rules.stream().allMatch(rule -> rule.test(position, move));
    }

    private boolean isPromotionAllowed(Position position, Move move) {
        return move.promotion() == null
                || position.pieceAt(move.from()).map(piece -> piece.hasType(Piece.Type.PAWN)).orElse(false);
    }

    public boolean isInCheck(Position position) {
        return checkDetector.isInCheck(position.board(), position.turn());
    }

    public boolean isCheckmate(Position position) {
        return isInCheck(position) && !hasLegalMoves(position);
    }

    public boolean isStalemate(Position position) {
        return !isInCheck(position) && !hasLegalMoves(position);
    }

    public boolean hasLegalMoves(Position position) {
        return position.board().squaresOf(position.turn()).stream()
                .flatMap(from -> Square.all().stream().flatMap(to -> candidateMoves(from, to)))
                .anyMatch(move -> isValid(position, move));
    }

    private Stream<Move> candidateMoves(Square from, Square to) {
        if (to.rank() == Rank.R1 || to.rank() == Rank.R8) {
            return Stream.of(Move.of(from, to), Move.of(from, to, Piece.Type.QUEEN));
        }
        return Stream.of(Move.of(from, to));
    }
}