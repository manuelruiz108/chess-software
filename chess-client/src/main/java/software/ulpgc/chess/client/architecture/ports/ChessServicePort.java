package software.ulpgc.chess.client.architecture.ports;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Room;
import java.util.List;

public interface ChessServicePort {
    Room createRoom(String playerName);
    Room joinRoom(String roomCode, String playerName);
    List<Room> openRooms();
    Game sendMove(String roomCode, String player, String from, String to);
    Game fetchGame(String gameId);
    List<Game> fetchHistory();
    void subscribeRoom(String roomCode, Runnable onUpdate);
}