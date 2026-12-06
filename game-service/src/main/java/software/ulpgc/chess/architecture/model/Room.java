package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;
import java.util.Optional;

public final class Room {
    private final String code;
    private final String gameId;
    private final String whitePlayer;
    private final String blackPlayer;

    private Room(String code, String gameId, String whitePlayer, String blackPlayer) {
        this.code = code;
        this.gameId = gameId;
        this.whitePlayer = whitePlayer;
        this.blackPlayer = blackPlayer;
    }

    public static Room open(String code, String gameId, String whitePlayer) {
        return new Room(code, gameId, whitePlayer, null);
    }

    public static Room restore(String code, String gameId, String whitePlayer, String blackPlayer) {
        return new Room(code, gameId, whitePlayer, blackPlayer);
    }

    public Room join(String opponent) {
        if (opponent == null || opponent.isBlank()) {
            throw new IllegalArgumentException("Player name is required");
        }
        if (isFull() || whitePlayer.equals(opponent)) {
            throw new IllegalStateException("Room unavailable");
        }
        return new Room(code, gameId, whitePlayer, opponent);
    }

    public Room withNextGame(String nextGameId, boolean swapSides) {
        if (!isFull()) {
            throw new IllegalStateException("La sala no tiene dos jugadores");
        }
        return swapSides
                ? new Room(code, nextGameId, blackPlayer, whitePlayer)
                : new Room(code, nextGameId, whitePlayer, blackPlayer);
    }

    public boolean isFull() {
        return blackPlayer != null;
    }

    public Optional<Color> colorOf(String player) {
        if (whitePlayer.equals(player)) {
            return Optional.of(Color.WHITE);
        }
        if (blackPlayer != null && blackPlayer.equals(player)) {
            return Optional.of(Color.BLACK);
        }
        return Optional.empty();
    }

    public boolean canMove(String player, Game game) {
        return isFull() && switch (game.position().turn()) {
            case WHITE -> whitePlayer.equals(player);
            case BLACK -> blackPlayer.equals(player);
        };
    }

    public String code() {
        return code;
    }

    public String gameId() {
        return gameId;
    }

    public String whitePlayer() {
        return whitePlayer;
    }

    public Optional<String> blackPlayer() {
        return Optional.ofNullable(blackPlayer);
    }
}