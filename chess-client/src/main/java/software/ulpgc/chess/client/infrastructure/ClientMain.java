package software.ulpgc.chess.client.infrastructure;

import software.ulpgc.chess.client.architecture.ports.ChessServicePort;
import software.ulpgc.chess.client.architecture.usecases.CreateRoomUseCase;
import software.ulpgc.chess.client.architecture.usecases.JoinRoomUseCase;
import software.ulpgc.chess.client.architecture.usecases.ListRoomsUseCase;
import software.ulpgc.chess.client.architecture.usecases.MakeMoveUseCase;
import software.ulpgc.chess.client.architecture.usecases.SyncGameUseCase;
import software.ulpgc.chess.client.infrastructure.adapters.FakeChessServiceAdapter;
import software.ulpgc.chess.client.infrastructure.adapters.HttpChessServiceAdapter;
import software.ulpgc.chess.client.infrastructure.adapters.ui.LobbyFrame;
import javax.swing.SwingUtilities;
import java.util.List;

public final class ClientMain {
    public static void main(String[] args) {
        ChessServicePort gateway = createGateway(List.of(args));
        CreateRoomUseCase createRoom = new CreateRoomUseCase(gateway);
        JoinRoomUseCase joinRoom = new JoinRoomUseCase(gateway);
        ListRoomsUseCase listRooms = new ListRoomsUseCase(gateway);
        MakeMoveUseCase makeMove = new MakeMoveUseCase(gateway);
        SyncGameUseCase syncGame = new SyncGameUseCase(gateway);

        SwingUtilities.invokeLater(() ->
                new LobbyFrame(createRoom, joinRoom, listRooms, makeMove, syncGame).setVisible(true));
    }

    private static ChessServicePort createGateway(List<String> args) {
        if (args.contains("--fake") || "true".equalsIgnoreCase(System.getenv("CHESS_OFFLINE"))) {
            return new FakeChessServiceAdapter();
        }
        String host = System.getenv().getOrDefault("CHESS_HOST", "localhost");
        int port = Integer.parseInt(System.getenv().getOrDefault("CHESS_PORT", "8080"));
        return new HttpChessServiceAdapter(host, port);
    }
}