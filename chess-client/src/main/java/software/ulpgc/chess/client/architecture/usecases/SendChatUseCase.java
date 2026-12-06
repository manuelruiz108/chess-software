package software.ulpgc.chess.client.architecture.usecases;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.client.architecture.ports.ChessServicePort;

public final class SendChatUseCase {
    private final ChessServicePort service;

    public SendChatUseCase(ChessServicePort service) {
        this.service = service;
    }

    public Game execute(String roomCode, String player, String text) {
        if (roomCode == null || roomCode.isBlank() || player == null || player.isBlank()) {
            throw new IllegalStateException("Debes estar dentro de una sala para enviar mensajes");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Escribe un mensaje antes de enviar");
        }
        return service.sendChatMessage(roomCode, player, text.trim());
    }
}