package software.ulpgc.chess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.TimeControl;
import software.ulpgc.chess.architecture.ports.out.GameStore;
import software.ulpgc.chess.architecture.ports.out.RoomNotifier;
import software.ulpgc.chess.architecture.ports.out.RoomStore;
import software.ulpgc.chess.architecture.usecases.CreateRoom;
import software.ulpgc.chess.architecture.usecases.JoinRoom;
import software.ulpgc.chess.architecture.usecases.OfferDraw;
import software.ulpgc.chess.architecture.usecases.PlayMove;
import software.ulpgc.chess.architecture.usecases.ResignGame;
import software.ulpgc.chess.infrastructure.adapters.JsonGameCodec;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class ChessBackendTest {

    private InMemoryRoomStore roomStore;
    private InMemoryGameStore gameStore;
    private CreateRoom createRoom;
    private JoinRoom joinRoom;
    private PlayMove playMove;
    private ResignGame resignGame;
    private OfferDraw offerDraw;

    @BeforeEach
    void setUp() {
        roomStore = new InMemoryRoomStore();
        gameStore = new InMemoryGameStore();
        RoomNotifier noopNotifier = new NoopRoomNotifier();
        AtomicInteger counter = new AtomicInteger(1);

        createRoom = new CreateRoom(roomStore, gameStore, () -> String.format("ROOM%02d", counter.getAndIncrement()));
        joinRoom = new JoinRoom(roomStore, gameStore, noopNotifier);
        playMove = new PlayMove(roomStore, gameStore, MoveValidator.defaultRules(), noopNotifier);
        resignGame = new ResignGame(roomStore, gameStore, noopNotifier);
        offerDraw = new OfferDraw(roomStore, gameStore, noopNotifier);
    }

    @Test
    void crearYUnirseASalaFuncionaYRechazaSalaLlena() {
        Room created = createRoom.execute("Ana", TimeControl.FIVE_MINUTES);
        assertNotNull(created.code());
        assertEquals("Ana", created.whitePlayer());
        assertTrue(created.blackPlayer().isEmpty());

        Room joined = joinRoom.execute(created.code(), "Luis");
        assertEquals(Optional.of("Luis"), joined.blackPlayer());

        assertThrows(IllegalStateException.class, () ->
                joinRoom.execute(created.code(), "Carlos")
        );
    }

    @Test
    void movimientoValidoCambiaTurnoYRechazaTurnoIncorrecto() {
        Room room = createRoom.execute("Ana", TimeControl.FIVE_MINUTES);
        joinRoom.execute(room.code(), "Luis");

        Game afterE4 = playMove.execute(room.code(), "Ana", Move.parse("e2", "e4"));
        assertEquals(1, afterE4.moves().size());
        assertEquals("e4", afterE4.moves().get(0).san());

        assertThrows(IllegalStateException.class, () ->
                playMove.execute(room.code(), "Ana", Move.parse("d2", "d4"))
        );
    }

    @Test
    void rechazaMovimientoIlegalSegunReglasFide() {
        Room room = createRoom.execute("Ana", TimeControl.FIVE_MINUTES);
        joinRoom.execute(room.code(), "Luis");

        assertThrows(RuntimeException.class, () ->
                playMove.execute(room.code(), "Ana", Move.parse("f1", "c4"))
        );
    }

    @Test
    void detectaJaqueMateDelPastorYFinalizaPartida() {
        Room room = createRoom.execute("Ana", TimeControl.FIVE_MINUTES);
        joinRoom.execute(room.code(), "Luis");

        playMove.execute(room.code(), "Ana", Move.parse("e2", "e4"));
        playMove.execute(room.code(), "Luis", Move.parse("e7", "e5"));
        playMove.execute(room.code(), "Ana", Move.parse("d1", "h5"));
        playMove.execute(room.code(), "Luis", Move.parse("b8", "c6"));
        playMove.execute(room.code(), "Ana", Move.parse("f1", "c4"));
        playMove.execute(room.code(), "Luis", Move.parse("g8", "f6"));
        Game checkmate = playMove.execute(room.code(), "Ana", Move.parse("h5", "f7"));

        assertEquals(State.FINISHED, checkmate.state());
        assertEquals(Game.Result.WHITE_WINS, checkmate.result());
    }

    @Test
    void rendicionYTablasPorAcuerdoFinalizanPartida() {
        Room room1 = createRoom.execute("Ana", TimeControl.FIVE_MINUTES);
        joinRoom.execute(room1.code(), "Luis");
        Game resigned = resignGame.execute(room1.code(), "Ana");
        assertEquals(State.FINISHED, resigned.state());
        assertEquals(Game.Result.BLACK_WINS, resigned.result());

        Room room2 = createRoom.execute("Ana", TimeControl.FIVE_MINUTES);
        joinRoom.execute(room2.code(), "Luis");
        offerDraw.execute(room2.code(), "Ana");
        Game drawn = offerDraw.execute(room2.code(), "Luis");
        assertEquals(State.FINISHED, drawn.state());
        assertEquals(Game.Result.DRAW, drawn.result());
    }

    @Test
    void serializacionJsonMantieneEstadoDeSalaYPartida() {
        JsonGameCodec codec = new JsonGameCodec();
        Room room = createRoom.execute("Ana", TimeControl.THREE_PLUS_TWO);
        joinRoom.execute(room.code(), "Luis");
        Game game = playMove.execute(room.code(), "Ana", Move.parse("e2", "e4"));

        String roomJson = codec.serialize(room);
        Room restoredRoom = codec.deserializeRoom(roomJson);
        assertEquals(room.code(), restoredRoom.code());

        String gameJson = codec.serialize(game);
        Game restoredGame = codec.deserialize(gameJson);
        assertEquals(game.id(), restoredGame.id());
        assertEquals(1, restoredGame.moves().size());
    }

    @Test
    void lanzarExcepcionSiSalaNoExiste() {
        assertThrows(NoSuchElementException.class, () ->
                joinRoom.execute("XXXXXX", "Luis")
        );
    }

    private static final class NoopRoomNotifier implements RoomNotifier {
        @Override
        public void notifyRoomReady(Room room) {
        }

        @Override
        public void notifyGameUpdated(String roomCode, Game game) {
        }
    }

    private static final class InMemoryRoomStore implements RoomStore {
        private final Map<String, Room> rooms = new HashMap<>();

        @Override
        public void save(Room room) {
            rooms.put(room.code(), room);
        }

        @Override
        public Optional<Room> load(String code) {
            return Optional.ofNullable(rooms.get(code));
        }

        @Override
        public List<Room> loadAll() {
            return new ArrayList<>(rooms.values());
        }
    }

    private static final class InMemoryGameStore implements GameStore {
        private final Map<String, Game> games = new HashMap<>();

        @Override
        public void save(Game game) {
            games.put(game.id(), game);
        }

        @Override
        public Optional<Game> load(String id) {
            return Optional.ofNullable(games.get(id));
        }

        @Override
        public List<Game> loadAll() {
            return new ArrayList<>(games.values());
        }
    }
}