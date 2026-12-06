package software.ulpgc.chess.client.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.client.architecture.ports.ChessServicePort;

public final class MakeMoveUseCase {
    private final ChessServicePort service;

    public MakeMoveUseCase(ChessServicePort service) {
        this.service = service;
    }

    public Game execute(String roomCode, String player, Square from, Square to) {
        return execute(roomCode, player, from, to, null);
    }

    public Game execute(String roomCode, String player, Square from, Square to, Piece.Type promotion) {
        if (from == null || to == null || from.equals(to)) {
            throw new IllegalArgumentException("Debes seleccionar origen y destino distintos");
        }
        return service.sendMove(roomCode, player, from.notation(), to.notation(), promotion);
    }
}