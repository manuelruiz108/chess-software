package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.CastlingRight;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Square;
import java.util.List;

public final class CheckDetector {
    private final List<Rule> attackRules;

    public CheckDetector(List<Rule> attackRules) {
        this.attackRules = List.copyOf(attackRules);
    }

    public boolean isInCheck(Board board, Color kingColor) {
        return board.findKing(kingColor)
                .map(kingSquare -> isSquareAttacked(board, kingSquare, kingColor.opposite()))
                .orElse(false);
    }

    private boolean isSquareAttacked(Board board, Square target, Color attackerColor) {
        Position attackPerspective = new Position(board, attackerColor, CastlingRight.none());
        return board.squaresOf(attackerColor).stream()
                .map(origin -> Move.of(origin, target))
                .anyMatch(move -> canAttack(attackPerspective, move));
    }

    private boolean canAttack(Position position, Move move) {
        return !move.from().equals(move.to())
                && attackRules.stream().allMatch(rule -> rule.test(position, move));
    }
}