package software.ulpgc.chess.client.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.TimeControl;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.client.architecture.ports.ChessServicePort;
import software.ulpgc.chess.infrastructure.adapters.JsonGameCodec;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public final class HttpChessServiceAdapter implements ChessServicePort {
    private final String httpBaseUrl;
    private final String wsBaseUrl;
    private final HttpClient client;
    private final JsonGameCodec codec;
    private final Gson gson;
    private final ScheduledExecutorService syncScheduler;

    private volatile WebSocket activeSocket;
    private volatile String subscribedRoom;
    private volatile Runnable subscribedCallback;
    private ScheduledFuture<?> syncTask;

    public HttpChessServiceAdapter(String host, int port) {
        this.httpBaseUrl = "http://" + host + ":" + port;
        this.wsBaseUrl = "ws://" + host + ":" + port;
        this.client = HttpClient.newHttpClient();
        this.codec = new JsonGameCodec();
        this.gson = new Gson();
        this.syncScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "chess-room-sync");
            t.setDaemon(true);
            return t;
        });
    }

    @Override
    public Room createRoom(String playerName, TimeControl timeControl) {
        String body = gson.toJson(Map.of(
                "player", playerName,
                "timeControl", timeControl.name()
        ));
        return codec.deserializeRoom(post("/rooms", body));
    }

    @Override
    public Game checkTimeout(String roomCode) {
        return codec.deserialize(post("/rooms/" + roomCode + "/timeout", "{}"));
    }

    @Override
    public Room joinRoom(String roomCode, String playerName) {
        String payload = post("/rooms/" + roomCode + "/join", gson.toJson(Map.of("player", playerName)));
        return codec.deserializeRoom(payload);
    }

    @Override
    public List<Room> openRooms() {
        JsonArray array = JsonParser.parseString(get("/rooms")).getAsJsonArray();
        List<Room> rooms = new ArrayList<>();
        array.forEach(item -> rooms.add(codec.deserializeRoom(item.toString())));
        return rooms;
    }

    @Override
    public Game sendMove(String roomCode, String player, String from, String to, Piece.Type promotion) {
        Map<String, String> payload = new HashMap<>();
        payload.put("player", player);
        payload.put("from", from);
        payload.put("to", to);
        if (promotion != null) {
            payload.put("promotion", promotion.name());
        }
        return codec.deserialize(post("/rooms/" + roomCode + "/moves", gson.toJson(payload)));
    }

    @Override
    public Game offerDraw(String roomCode, String player) {
        String body = gson.toJson(Map.of("player", player));
        return codec.deserialize(post("/rooms/" + roomCode + "/draw", body));
    }

    @Override
    public Game fetchGame(String gameId) {
        return codec.deserialize(get("/games/" + gameId));
    }

    @Override
    public List<Game> fetchHistory() {
        JsonArray array = JsonParser.parseString(get("/games")).getAsJsonArray();
        List<Game> games = new ArrayList<>();
        array.forEach(item -> games.add(codec.deserialize(item.toString())));
        return games;
    }

    @Override
    public void subscribeRoom(String roomCode, Runnable onUpdate) {
        this.subscribedRoom = roomCode;
        this.subscribedCallback = onUpdate;
        closeActiveSocket();
        connectWebSocket(roomCode, onUpdate);
        startSyncGuard(onUpdate);
    }

    private void connectWebSocket(String roomCode, Runnable onUpdate) {
        client.newWebSocketBuilder()
                .buildAsync(URI.create(wsBaseUrl + "/ws/rooms/" + roomCode), listenerFor(roomCode, onUpdate))
                .thenAccept(ws -> {
                    if (roomCode.equals(subscribedRoom)) {
                        activeSocket = ws;
                    } else {
                        ws.abort();
                    }
                });
    }

    private void startSyncGuard(Runnable onUpdate) {
        if (syncTask != null) {
            syncTask.cancel(false);
        }
        syncTask = syncScheduler.scheduleAtFixedRate(() -> {
            WebSocket ws = activeSocket;
            if (ws != null) {
                try {
                    ws.sendPing(ByteBuffer.wrap(new byte[]{1}));
                } catch (RuntimeException ignored) {
                    activeSocket = null;
                }
            }
            onUpdate.run();
        }, 1500, 1500, TimeUnit.MILLISECONDS);
    }

    private WebSocket.Listener listenerFor(String roomCode, Runnable onUpdate) {
        return new WebSocket.Listener() {
            private final StringBuilder buffer = new StringBuilder();

            @Override
            public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                buffer.append(data);
                if (last) {
                    buffer.setLength(0);
                    onUpdate.run();
                }
                webSocket.request(1);
                return null;
            }

            @Override
            public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
                activeSocket = null;
                scheduleReconnect(roomCode, onUpdate);
                return null;
            }

            @Override
            public void onError(WebSocket webSocket, Throwable error) {
                activeSocket = null;
                scheduleReconnect(roomCode, onUpdate);
            }
        };
    }

    private void scheduleReconnect(String roomCode, Runnable onUpdate) {
        syncScheduler.schedule(() -> {
            if (roomCode.equals(subscribedRoom) && activeSocket == null) {
                connectWebSocket(roomCode, onUpdate);
            }
        }, 1, TimeUnit.SECONDS);
    }

    private void closeActiveSocket() {
        WebSocket ws = activeSocket;
        activeSocket = null;
        if (ws != null) {
            ws.abort();
        }
    }

    private String get(String path) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(httpBaseUrl + path))
                .GET()
                .build();
        return send(request);
    }

    private String post(String path, String jsonBody) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(httpBaseUrl + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        return send(request);
    }

    private String send(HttpRequest request) {
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new IllegalStateException(extractError(response.body(), response.statusCode()));
            }
            return response.body();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo conectar con el servidor", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Petición interrumpida", e);
        }
    }

    private String extractError(String body, int status) {
        try {
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();
            return json.has("error") ? json.get("error").getAsString() : "Error HTTP " + status;
        } catch (RuntimeException e) {
            return "Error HTTP " + status;
        }
    }
    @Override
    public Game sendChatMessage(String roomCode, String player, String text) {
        String body = gson.toJson(Map.of("player", player, "text", text));
        return codec.deserialize(post("/rooms/" + roomCode + "/chat", body));
    }

    @Override
    public Game resign(String roomCode, String player) {
        String body = gson.toJson(Map.of("player", player));
        return codec.deserialize(post("/rooms/" + roomCode + "/resign", body));
    }

    @Override
    public Game requestRematch(String roomCode, String player) {
        String body = gson.toJson(Map.of("player", player));
        return codec.deserialize(post("/rooms/" + roomCode + "/rematch", body));
    }

    @Override
    public Room fetchRoom(String roomCode) {
        return codec.deserializeRoom(get("/rooms/" + roomCode));
    }
}