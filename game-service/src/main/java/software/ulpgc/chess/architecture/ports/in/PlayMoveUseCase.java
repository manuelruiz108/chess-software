package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;

public interface PlayMoveUseCase {
    Game execute(String roomCode, String player, Move move);
}