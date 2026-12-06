package software.ulpgc.chess.architecture.domain.rules;

import software.ulpgc.chess.architecture.domain.Rule;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;

public final class OccupancyRule implements Rule {
    @Override
    public boolean test(Position position, Move move) {
        return position.pieceAt(move.to())
                .map(target -> !target.isOwnedBy(position.turn()) && !target.isKing())
                .orElse(true);
    }
}