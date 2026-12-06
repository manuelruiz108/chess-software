package software.ulpgc.chess.infrastructure.adapters;

import io.javalin.websocket.WsConfig;
import io.javalin.websocket.WsContext;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.out.RoomNotifier;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class WebSocketRoomNotifier implements RoomNotifier {
    private final Map<String, Set<WsContext>> sessions = new ConcurrentHashMap<>();
    private final JsonGameCodec codec;

    public WebSocketRoomNotifier(JsonGameCodec codec) {
        this.codec = codec;
    }

    public void register(WsConfig config) {
        config.onConnect(ctx -> sessions
                .computeIfAbsent(ctx.pathParam("code").toUpperCase(), key -> ConcurrentHashMap.newKeySet())
                .add(ctx));
        config.onClose(ctx -> sessions
                .getOrDefault(ctx.pathParam("code").toUpperCase(), Set.of())
                .remove(ctx));
    }

    @Override
    public void notifyRoomReady(Room room) {
        broadcast(room.code(), codec.serialize(room));
    }

    @Override
    public void notifyGameUpdated(String roomCode, Game game) {
        broadcast(roomCode, codec.serialize(game));
    }

    private void broadcast(String roomCode, String payload) {
        sessions.getOrDefault(roomCode.toUpperCase(), Set.of()).stream()
                .filter(ctx -> ctx.session.isOpen())
                .forEach(ctx -> ctx.send(payload));
    }
}