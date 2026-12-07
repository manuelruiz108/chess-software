package software.ulpgc.chess.client.infrastructure.adapters;

import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.TimeControl;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.client.architecture.ports.ChessServicePort;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

public final class FakeChessServiceAdapter implements ChessServicePort {
    private final Map<String, Room> rooms = new HashMap<>();
    private final Map<String, Game> games = new HashMap<>();
    private final Map<String, Runnable> listeners = new HashMap<>();
    private final MoveValidator validator = MoveValidator.defaultRules();

    @Override
    public Room createRoom(String playerName, TimeControl timeControl) {
        Game game = Game.create(UUID.randomUUID().toString(), timeControl);
        Room room = Room.open("LOCAL1", game.id(), playerName);
        games.put(game.id(), game);
        rooms.put(room.code(), room);
        return room;
    }

    @Override
    public Room joinRoom(String roomCode, String playerName) {
        Room room = rooms.get(roomCode);
        if (room == null) throw new NoSuchElementException("Sala no encontrada");
        Room joined = room.join(playerName);
        rooms.put(roomCode, joined);
        Game current = games.get(joined.gameId());
        if (current != null) {
            games.put(current.id(), current.startClock(System.currentTimeMillis()));
        }
        notifyRoom(roomCode);
        return joined;
    }

    @Override
    public Game checkTimeout(String roomCode) {
        Room room = rooms.get(roomCode);
        if (room == null) throw new NoSuchElementException("Sala no encontrada");
        Game updated = games.get(room.gameId()).checkTimeout(System.currentTimeMillis());
        games.put(updated.id(), updated);
        notifyRoom(roomCode);
        return updated;
    }

    @Override
    public List<Room> openRooms() {
        return rooms.values().stream().filter(room -> !room.isFull()).toList();
    }

    @Override
    public Game sendMove(String roomCode, String player, String from, String to, Piece.Type promotion) {
        Room room = rooms.get(roomCode);
        if (room == null) throw new NoSuchElementException("Sala no encontrada");
        Game current = games.get(room.gameId());
        if (!room.canMove(player, current)) {
            throw new IllegalStateException("No es tu turno o falta el rival");
        }
        String promotionName = promotion != null ? promotion.name() : null;
        Game updated = current.play(Move.parse(from, to, promotionName), validator);
        games.put(updated.id(), updated);
        notifyRoom(roomCode);
        return updated;
    }

    @Override
    public Game offerDraw(String roomCode, String player) {
        Room room = rooms.get(roomCode);
        if (room == null) throw new NoSuchElementException("Sala no encontrada");
        Color sender = room.colorOf(player)
                .orElseThrow(() -> new IllegalStateException("No perteneces a esta sala"));
        Game current = games.get(room.gameId());
        Game updated = current.offerDraw(sender);
        games.put(updated.id(), updated);
        notifyRoom(roomCode);
        return updated;
    }

    @Override
    public Game fetchGame(String gameId) {
        return games.get(gameId);
    }

    @Override
    public List<Game> fetchHistory() {
        return List.copyOf(games.values());
    }

    @Override
    public void subscribeRoom(String roomCode, Runnable onUpdate) {
        listeners.put(roomCode, onUpdate);
    }

    private void notifyRoom(String roomCode) {
        Runnable listener = listeners.get(roomCode);
        if (listener != null) listener.run();
    }
    @Override
    public Game sendChatMessage(String roomCode, String player, String text) {
        Room room = rooms.get(roomCode);
        if (room == null) throw new NoSuchElementException("Sala no encontrada");
        Color senderColor = room.colorOf(player)
                .orElseThrow(() -> new IllegalStateException("No perteneces a esta sala"));
        Game updated = games.get(room.gameId()).sendMessage(player, senderColor, text);
        games.put(updated.id(), updated);
        notifyRoom(roomCode);
        return updated;
    }
    @Override
    public Game resign(String roomCode, String player) {
        Room room = rooms.get(roomCode);
        if (room == null) throw new NoSuchElementException("Sala no encontrada");
        Color sender = room.colorOf(player)
                .orElseThrow(() -> new IllegalStateException("No perteneces a esta sala"));
        Game updated = games.get(room.gameId()).resign(sender);
        games.put(updated.id(), updated);
        notifyRoom(roomCode);
        return updated;
    }

    @Override
    public Game requestRematch(String roomCode, String player) {
        Room room = rooms.get(roomCode);
        if (room == null) throw new NoSuchElementException("Sala no encontrada");
        Color sender = room.colorOf(player)
                .orElseThrow(() -> new IllegalStateException("No perteneces a esta sala"));
        Game current = games.get(room.gameId());
        if (current.nextGameId().isPresent()) {
            return games.get(current.nextGameId().get());
        }
        if (current.rematchRequestedBy().isEmpty() || current.rematchRequestedBy().get() == sender) {
            Game requested = current.requestRematch(sender);
            games.put(requested.id(), requested);
            notifyRoom(roomCode);
            return requested;
        }
        Game nextGame = Game.create(UUID.randomUUID().toString(), current.timeControl())
                .startClock(System.currentTimeMillis());
        Room rotated = room.withNextGame(nextGame.id(), true);
        games.put(current.id(), current.linkNextGame(nextGame.id()));
        games.put(nextGame.id(), nextGame);
        rooms.put(roomCode, rotated);
        notifyRoom(roomCode);
        return nextGame;
    }

    @Override
    public Room fetchRoom(String roomCode) {
        Room room = rooms.get(roomCode);
        if (room == null) throw new NoSuchElementException("Sala no encontrada");
        return room;
    }
}