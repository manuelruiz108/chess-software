package software.ulpgc.chess.client.architecture.ports;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.TimeControl;
import software.ulpgc.chess.architecture.model.board.Piece;
import java.util.List;

public interface ChessServicePort {
    Room createRoom(String playerName, TimeControl timeControl);
    Room joinRoom(String roomCode, String playerName);
    Room fetchRoom(String roomCode);
    List<Room> openRooms();
    Game sendMove(String roomCode, String player, String from, String to, Piece.Type promotion);
    Game offerDraw(String roomCode, String player);
    Game resign(String roomCode, String player);
    Game requestRematch(String roomCode, String player);
    Game checkTimeout(String roomCode);
    Game sendChatMessage(String roomCode, String player, String text);
    Game fetchGame(String gameId);
    List<Game> fetchHistory();
    void subscribeRoom(String roomCode, Runnable onUpdate);

    default Room createRoom(String playerName) {
        return createRoom(playerName, TimeControl.FIVE_MINUTES);
    }

    default Game sendMove(String roomCode, String player, String from, String to) {
        return sendMove(roomCode, player, from, to, null);
    }
}