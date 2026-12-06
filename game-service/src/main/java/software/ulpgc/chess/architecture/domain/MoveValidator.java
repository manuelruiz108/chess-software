package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.rules.BishopRule;
import software.ulpgc.chess.architecture.domain.rules.KingRule;
import software.ulpgc.chess.architecture.domain.rules.KnightRule;
import software.ulpgc.chess.architecture.domain.rules.OccupancyRule;
import software.ulpgc.chess.architecture.domain.rules.PawnRule;
import software.ulpgc.chess.architecture.domain.rules.QueenRule;
import software.ulpgc.chess.architecture.domain.rules.RookRule;
import software.ulpgc.chess.architecture.domain.rules.TurnRule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import java.util.List;

public final class MoveValidator {
    private final List<Rule> rules;

    private MoveValidator(List<Rule> rules) {
        this.rules = List.copyOf(rules);
    }

    public static MoveValidator of(Rule... rules) {
        return new MoveValidator(List.of(rules));
    }

    public static MoveValidator defaultRules() {
        return of(
                new TurnRule(),
                new OccupancyRule(),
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
                && rules.stream().allMatch(rule -> rule.test(position, move));
    }
}