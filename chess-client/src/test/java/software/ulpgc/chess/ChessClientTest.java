package software.ulpgc.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.TimeControl;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.client.architecture.ports.ChessServicePort;
import software.ulpgc.chess.client.architecture.usecases.CheckTimeoutUseCase;
import software.ulpgc.chess.client.architecture.usecases.CreateRoomUseCase;
import software.ulpgc.chess.client.architecture.usecases.JoinRoomUseCase;
import software.ulpgc.chess.client.architecture.usecases.ListRoomsUseCase;
import software.ulpgc.chess.client.architecture.usecases.MakeMoveUseCase;
import software.ulpgc.chess.client.architecture.usecases.OfferDrawUseCase;
import software.ulpgc.chess.client.architecture.usecases.RematchUseCase;
import software.ulpgc.chess.client.architecture.usecases.ResignUseCase;
import software.ulpgc.chess.client.architecture.usecases.SendChatUseCase;
import software.ulpgc.chess.client.architecture.usecases.SyncGameUseCase;
import software.ulpgc.chess.client.infrastructure.adapters.FakeChessServiceAdapter;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ChessClientTest {

    private CreateRoomUseCase createRoom;
    private JoinRoomUseCase joinRoom;
    private ListRoomsUseCase listRooms;
    private MakeMoveUseCase makeMove;
    private SendChatUseCase sendChat;
    private OfferDrawUseCase offerDraw;
    private ResignUseCase resign;
    private RematchUseCase rematch;
    private CheckTimeoutUseCase checkTimeout;
    private SyncGameUseCase syncGame;

    @BeforeEach
    void setUp() {
        ChessServicePort fakeService = new FakeChessServiceAdapter();
        createRoom = new CreateRoomUseCase(fakeService);
        joinRoom = new JoinRoomUseCase(fakeService);
        listRooms = new ListRoomsUseCase(fakeService);
        makeMove = new MakeMoveUseCase(fakeService);
        sendChat = new SendChatUseCase(fakeService);
        offerDraw = new OfferDrawUseCase(fakeService);
        resign = new ResignUseCase(fakeService);
        rematch = new RematchUseCase(fakeService);
        checkTimeout = new CheckTimeoutUseCase(fakeService);
        syncGame = new SyncGameUseCase(fakeService);
    }

    @Test
    void flujoCompletoDeSalaJugadaYChatSinRed() {
        Room created = createRoom.execute("Ana", TimeControl.FIVE_MINUTES);
        assertTrue(created.blackPlayer().isEmpty());
        assertEquals(1, listRooms.execute().size());

        Room joined = joinRoom.execute(created.code(), "Luis");
        assertEquals(Optional.of("Luis"), joined.blackPlayer());

        Game afterMove = makeMove.execute(created.code(), "Ana", Square.from("e2"), Square.from("e4"), null);
        assertEquals(1, afterMove.moves().size());
        assertEquals("e4", afterMove.moves().get(0).san());

        Game afterChat = sendChat.execute(created.code(), "Luis", "Buena apertura");
        assertNotNull(afterChat);

        List<Game> history = syncGame.history();
        assertFalse(history.isEmpty());
    }

    @Test
    void rechazaMovimientoAntesDeUnirseRivalOFueraDeTurno() {
        Room created = createRoom.execute("Ana", TimeControl.FIVE_MINUTES);

        assertThrows(RuntimeException.class, () ->
                makeMove.execute(created.code(), "Ana", Square.from("e2"), Square.from("e4"), null)
        );

        joinRoom.execute(created.code(), "Luis");
        makeMove.execute(created.code(), "Ana", Square.from("e2"), Square.from("e4"), null);

        assertThrows(RuntimeException.class, () ->
                makeMove.execute(created.code(), "Ana", Square.from("d2"), Square.from("d4"), null)
        );
    }

    @Test
    void rechazaMovimientoIlegalSegunReglasFide() {
        Room created = createRoom.execute("Ana", TimeControl.FIVE_MINUTES);
        joinRoom.execute(created.code(), "Luis");

        assertThrows(RuntimeException.class, () ->
                makeMove.execute(created.code(), "Ana", Square.from("e2"), Square.from("e5"), null)
        );
    }

    @Test
    void permiteEnroqueCortoYRegistraNotacionAlgebraica() {
        Room room = createRoom.execute("Ana", TimeControl.THREE_PLUS_TWO);
        joinRoom.execute(room.code(), "Luis");

        makeMove.execute(room.code(), "Ana", Square.from("e2"), Square.from("e4"), null);
        makeMove.execute(room.code(), "Luis", Square.from("e7"), Square.from("e5"), null);
        makeMove.execute(room.code(), "Ana", Square.from("g1"), Square.from("f3"), null);
        makeMove.execute(room.code(), "Luis", Square.from("b8"), Square.from("c6"), null);
        makeMove.execute(room.code(), "Ana", Square.from("f1"), Square.from("c4"), null);
        makeMove.execute(room.code(), "Luis", Square.from("g8"), Square.from("f6"), null);

        Game afterCastle = makeMove.execute(room.code(), "Ana", Square.from("e1"), Square.from("g1"), null);
        assertEquals("O-O", afterCastle.moves().get(afterCastle.moves().size() - 1).san());
    }

    @Test
    void permiteCoronacionDePeonADama() {
        Room room = createRoom.execute("Ana", TimeControl.FIVE_MINUTES);
        joinRoom.execute(room.code(), "Luis");

        makeMove.execute(room.code(), "Ana", Square.from("a2"), Square.from("a4"), null);
        makeMove.execute(room.code(), "Luis", Square.from("b7"), Square.from("b5"), null);
        makeMove.execute(room.code(), "Ana", Square.from("a4"), Square.from("b5"), null);
        makeMove.execute(room.code(), "Luis", Square.from("g8"), Square.from("f6"), null);
        makeMove.execute(room.code(), "Ana", Square.from("b5"), Square.from("b6"), null);
        makeMove.execute(room.code(), "Luis", Square.from("f6"), Square.from("g8"), null);
        makeMove.execute(room.code(), "Ana", Square.from("b6"), Square.from("b7"), null);
        makeMove.execute(room.code(), "Luis", Square.from("g8"), Square.from("f6"), null);

        Game promoted = makeMove.execute(room.code(), "Ana", Square.from("b7"), Square.from("a8"), Piece.Type.QUEEN);
        String lastSan = promoted.moves().get(promoted.moves().size() - 1).san();
        assertTrue(lastSan.contains("=Q"));
    }

    @Test
    void partidaCompletaHastaJaqueMateYRegistroEnHistorico() {
        Room room = createRoom.execute("Ana", TimeControl.FIVE_MINUTES);
        joinRoom.execute(room.code(), "Luis");

        makeMove.execute(room.code(), "Ana", Square.from("e2"), Square.from("e4"), null);
        makeMove.execute(room.code(), "Luis", Square.from("e7"), Square.from("e5"), null);
        makeMove.execute(room.code(), "Ana", Square.from("d1"), Square.from("h5"), null);
        makeMove.execute(room.code(), "Luis", Square.from("b8"), Square.from("c6"), null);
        makeMove.execute(room.code(), "Ana", Square.from("f1"), Square.from("c4"), null);
        makeMove.execute(room.code(), "Luis", Square.from("g8"), Square.from("f6"), null);
        Game checkmate = makeMove.execute(room.code(), "Ana", Square.from("h5"), Square.from("f7"), null);

        assertEquals(State.FINISHED, checkmate.state());
        assertEquals(Game.Result.WHITE_WINS, checkmate.result());
        assertTrue(syncGame.history().stream().anyMatch(g -> g.id().equals(checkmate.id())));
    }

    @Test
    void rendicionYTablasActualizanEstadoYBloqueanNuevasJugadas() {
        Room room1 = createRoom.execute("Ana", TimeControl.FIVE_MINUTES);
        joinRoom.execute(room1.code(), "Luis");
        Game resigned = resign.execute(room1.code(), "Ana");
        assertEquals(State.FINISHED, resigned.state());
        assertEquals(Game.Result.BLACK_WINS, resigned.result());

        assertThrows(RuntimeException.class, () ->
                makeMove.execute(room1.code(), "Luis", Square.from("e7"), Square.from("e5"), null)
        );

        Room room2 = createRoom.execute("Ana", TimeControl.FIVE_MINUTES);
        joinRoom.execute(room2.code(), "Luis");
        offerDraw.execute(room2.code(), "Ana");
        Game drawn = offerDraw.execute(room2.code(), "Luis");
        assertEquals(State.FINISHED, drawn.state());
        assertEquals(Game.Result.DRAW, drawn.result());
    }

    @Test
    void revanchaCreaNuevaPartidaReiniciadaTrasFinalizar() {
        Room room = createRoom.execute("Ana", TimeControl.FIVE_MINUTES);
        joinRoom.execute(room.code(), "Luis");
        Game finished = resign.execute(room.code(), "Luis");
        assertEquals(State.FINISHED, finished.state());

        rematch.execute(room.code(), "Ana");
        Game restarted = rematch.execute(room.code(), "Luis");

        assertNotEquals(finished.id(), restarted.id());
        assertEquals(State.IN_PROGRESS, restarted.state());
        assertTrue(restarted.moves().isEmpty());
    }

    @Test
    void comprobacionDeTimeoutYSalasConDistintosControlesDeTiempo() {
        Room roomA = createRoom.execute("Ana", TimeControl.ONE_PLUS_ONE);
        assertEquals("Ana", roomA.whitePlayer());
        assertFalse(listRooms.execute().isEmpty());

        joinRoom.execute(roomA.code(), "Luis");
        Game active = checkTimeout.execute(roomA.code());
        assertEquals(State.IN_PROGRESS, active.state());

        assertThrows(RuntimeException.class, () -> joinRoom.execute(roomA.code(), "Marta"));
        assertThrows(RuntimeException.class, () -> joinRoom.execute("NOEXISTE", "Marta"));

        Room roomB = createRoom.execute("Carlos", TimeControl.TEN_PLUS_FIVE);
        assertEquals("Carlos", roomB.whitePlayer());
        assertTrue(roomB.blackPlayer().isEmpty());
    }
}