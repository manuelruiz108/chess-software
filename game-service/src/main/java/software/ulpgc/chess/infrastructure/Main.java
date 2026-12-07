package software.ulpgc.chess.infrastructure;

import com.google.gson.JsonSyntaxException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.operations.CreateRoomOperation;
import software.ulpgc.chess.architecture.operations.GetRoomOperation;
import software.ulpgc.chess.architecture.operations.JoinRoomOperation;
import software.ulpgc.chess.architecture.operations.ListRoomsOperation;
import software.ulpgc.chess.architecture.operations.OfferDrawOperation;
import software.ulpgc.chess.architecture.operations.RematchOperation;
import software.ulpgc.chess.architecture.operations.ResignOperation;
import software.ulpgc.chess.architecture.operations.RetrieveGameOperation;
import software.ulpgc.chess.architecture.operations.SendChatOperation;
import software.ulpgc.chess.architecture.operations.TimeoutOperation;
import software.ulpgc.chess.architecture.operations.UpdateGameOperation;
import software.ulpgc.chess.architecture.ports.in.CheckTimeoutUseCase;
import software.ulpgc.chess.architecture.ports.in.CreateRoomUseCase;
import software.ulpgc.chess.architecture.ports.in.GetGameUseCase;
import software.ulpgc.chess.architecture.ports.in.GetHistoryUseCase;
import software.ulpgc.chess.architecture.ports.in.GetRoomUseCase;
import software.ulpgc.chess.architecture.ports.in.JoinRoomUseCase;
import software.ulpgc.chess.architecture.ports.in.ListRoomsUseCase;
import software.ulpgc.chess.architecture.ports.in.OfferDrawUseCase;
import software.ulpgc.chess.architecture.ports.in.PlayMoveUseCase;
import software.ulpgc.chess.architecture.ports.in.RequestRematchUseCase;
import software.ulpgc.chess.architecture.ports.in.ResignGameUseCase;
import software.ulpgc.chess.architecture.ports.in.SendChatMessageUseCase;
import software.ulpgc.chess.architecture.ports.out.GameStore;
import software.ulpgc.chess.architecture.ports.out.Input;
import software.ulpgc.chess.architecture.ports.out.Output;
import software.ulpgc.chess.architecture.ports.out.RoomStore;
import software.ulpgc.chess.architecture.usecases.CheckTimeout;
import software.ulpgc.chess.architecture.usecases.CreateRoom;
import software.ulpgc.chess.architecture.usecases.GetGame;
import software.ulpgc.chess.architecture.usecases.GetHistory;
import software.ulpgc.chess.architecture.usecases.GetRoom;
import software.ulpgc.chess.architecture.usecases.JoinRoom;
import software.ulpgc.chess.architecture.usecases.ListRooms;
import software.ulpgc.chess.architecture.usecases.OfferDraw;
import software.ulpgc.chess.architecture.usecases.PlayMove;
import software.ulpgc.chess.architecture.usecases.RequestRematch;
import software.ulpgc.chess.architecture.usecases.ResignGame;
import software.ulpgc.chess.architecture.usecases.SendChatMessage;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.chess.infrastructure.adapters.JavalinContextOutput;
import software.ulpgc.chess.infrastructure.adapters.JsonGameCodec;
import software.ulpgc.chess.infrastructure.adapters.WebSocketRoomNotifier;
import software.ulpgc.chess.infrastructure.adapters.persistence.FileGameStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.FileRoomStore;
import software.ulpgc.chess.infrastructure.adapters.persistence.MySqlGameStore;
import java.nio.file.Path;
import java.util.UUID;

public final class Main {
    public static void main(String[] args) {
        JsonGameCodec codec = new JsonGameCodec();
        GameStore gameStore = createGameStore(codec);
        RoomStore roomStore = new FileRoomStore(Path.of("rooms"), codec);
        WebSocketRoomNotifier notifier = new WebSocketRoomNotifier(codec);

        CreateRoomUseCase createRoom = new CreateRoom(roomStore, gameStore, Main::shortCode);
        JoinRoomUseCase joinRoom = new JoinRoom(roomStore, gameStore, notifier);
        ListRoomsUseCase listRooms = new ListRooms(roomStore);
        GetRoomUseCase getRoom = new GetRoom(roomStore);
        PlayMoveUseCase playMove = new PlayMove(roomStore, gameStore, MoveValidator.defaultRules(), notifier);
        OfferDrawUseCase offerDraw = new OfferDraw(roomStore, gameStore, notifier);
        ResignGameUseCase resignGame = new ResignGame(roomStore, gameStore, notifier);
        RequestRematchUseCase requestRematch = new RequestRematch(roomStore, gameStore, notifier);
        CheckTimeoutUseCase checkTimeout = new CheckTimeout(roomStore, gameStore, notifier);
        SendChatMessageUseCase sendChat = new SendChatMessage(roomStore, gameStore, notifier);
        GetGameUseCase getGame = new GetGame(gameStore);
        GetHistoryUseCase getHistory = new GetHistory(gameStore);

        Javalin.create()
                .exception(JsonSyntaxException.class, (e, ctx) ->
                        ctx.status(400).contentType("application/json").result("{\"error\":\"Malformed JSON\"}"))
                .post("/rooms", ctx -> new CreateRoomOperation(inputOf(ctx, codec), outputOf(ctx), createRoom, codec).execute())
                .get("/rooms", ctx -> new ListRoomsOperation(outputOf(ctx), listRooms, codec).execute())
                .get("/rooms/{code}", ctx -> new GetRoomOperation(inputOf(ctx, codec), outputOf(ctx), getRoom, codec).execute())
                .post("/rooms/{code}/join", ctx -> new JoinRoomOperation(inputOf(ctx, codec), outputOf(ctx), joinRoom, codec).execute())
                .post("/rooms/{code}/moves", ctx -> new UpdateGameOperation(inputOf(ctx, codec), outputOf(ctx), playMove, codec).execute())
                .post("/rooms/{code}/draw", ctx -> new OfferDrawOperation(inputOf(ctx, codec), outputOf(ctx), offerDraw, codec).execute())
                .post("/rooms/{code}/resign", ctx -> new ResignOperation(inputOf(ctx, codec), outputOf(ctx), resignGame, codec).execute())
                .post("/rooms/{code}/rematch", ctx -> new RematchOperation(inputOf(ctx, codec), outputOf(ctx), requestRematch, codec).execute())
                .post("/rooms/{code}/timeout", ctx -> new TimeoutOperation(inputOf(ctx, codec), outputOf(ctx), checkTimeout, codec).execute())
                .post("/rooms/{code}/chat", ctx -> new SendChatOperation(inputOf(ctx, codec), outputOf(ctx), sendChat, codec).execute())
                .get("/games/{id}", ctx -> new RetrieveGameOperation(inputOf(ctx, codec), outputOf(ctx), getGame, getHistory, codec).execute())
                .get("/games", ctx -> new RetrieveGameOperation(inputOf(ctx, codec), outputOf(ctx), getGame, getHistory, codec).execute())
                .ws("/ws/rooms/{code}", notifier::register)
                .start(port());
    }

    private static GameStore createGameStore(JsonGameCodec codec) {
        String dbUrl = System.getenv("DB_URL");
        return dbUrl != null && !dbUrl.isBlank()
                ? new MySqlGameStore(dbUrl, System.getenv("DB_USER"), System.getenv("DB_PASSWORD"), codec, codec)
                : new FileGameStore(Path.of("games"), codec, codec);
    }

    private static Input inputOf(Context ctx, JsonGameCodec codec) {
        return new JavalinContextInput(ctx, codec.parseFields(ctx.body()));
    }

    private static Output outputOf(Context ctx) {
        return new JavalinContextOutput(ctx);
    }

    private static String shortCode() {
        return UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private static int port() {
        return Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
    }
}