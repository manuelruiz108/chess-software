package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.CastlingRight;
import software.ulpgc.chess.architecture.model.ChatMessage;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.TimeControl;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.architecture.ports.out.GameDeserializer;
import software.ulpgc.chess.architecture.ports.out.GameSerializer;
import software.ulpgc.chess.architecture.ports.out.RoomSerializer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class JsonGameCodec implements GameSerializer, GameDeserializer, RoomSerializer {
    private final Gson gson = new Gson();

    public Map<String, String> parseFields(String raw) {
        if (raw == null || raw.isBlank()) {
            return Map.of();
        }
        JsonObject object = JsonParser.parseString(raw).getAsJsonObject();
        Map<String, String> result = new HashMap<>();
        object.entrySet().stream()
                .filter(entry -> entry.getValue().isJsonPrimitive())
                .forEach(entry -> result.put(entry.getKey(), entry.getValue().getAsString()));
        return result;
    }

    @Override
    public String serialize(Game game) {
        return gson.toJson(toJsonObject(game));
    }

    @Override
    public String serializeGames(List<Game> games) {
        JsonArray array = new JsonArray();
        games.stream().map(this::toJsonObject).forEach(array::add);
        return gson.toJson(array);
    }

    @Override
    public Game deserialize(String raw) {
        JsonObject root = JsonParser.parseString(raw).getAsJsonObject();
        Square enPassant = root.has("enPassant") && !root.get("enPassant").isJsonNull()
                ? Square.from(root.get("enPassant").getAsString())
                : null;
        int halfMoveClock = root.has("halfMoveClock") ? root.get("halfMoveClock").getAsInt() : 0;
        Position position = new Position(
                readBoard(root.getAsJsonObject("board")),
                Color.valueOf(root.get("turn").getAsString()),
                readCastling(root),
                enPassant,
                halfMoveClock
        );
        Game.Result result = root.has("result")
                ? Game.Result.valueOf(root.get("result").getAsString())
                : Game.Result.ONGOING;
        Game.DrawReason drawReason = root.has("drawReason")
                ? Game.DrawReason.valueOf(root.get("drawReason").getAsString())
                : Game.DrawReason.NONE;
        Color drawOfferedBy = root.has("drawOfferedBy") && !root.get("drawOfferedBy").isJsonNull()
                ? Color.valueOf(root.get("drawOfferedBy").getAsString())
                : null;
        Color resignedBy = root.has("resignedBy") && !root.get("resignedBy").isJsonNull()
                ? Color.valueOf(root.get("resignedBy").getAsString())
                : null;
        Color rematchRequestedBy = root.has("rematchRequestedBy") && !root.get("rematchRequestedBy").isJsonNull()
                ? Color.valueOf(root.get("rematchRequestedBy").getAsString())
                : null;
        String nextGameId = root.has("nextGameId") && !root.get("nextGameId").isJsonNull()
                ? root.get("nextGameId").getAsString()
                : null;
        boolean inCheck = root.has("inCheck") && root.get("inCheck").getAsBoolean();
        boolean timeout = root.has("timeout") && root.get("timeout").getAsBoolean();
        TimeControl timeControl = root.has("timeControl")
                ? TimeControl.parse(root.get("timeControl").getAsString())
                : TimeControl.FIVE_MINUTES;
        long whiteTime = root.has("whiteTimeMillis") ? root.get("whiteTimeMillis").getAsLong() : timeControl.initialMillis();
        long blackTime = root.has("blackTimeMillis") ? root.get("blackTimeMillis").getAsLong() : timeControl.initialMillis();
        long lastTimestamp = root.has("lastTurnTimestamp") ? root.get("lastTurnTimestamp").getAsLong() : 0L;
        return Game.restore(
                root.get("id").getAsString(),
                position,
                State.valueOf(root.get("state").getAsString()),
                result,
                drawReason,
                drawOfferedBy,
                resignedBy,
                rematchRequestedBy,
                nextGameId,
                inCheck,
                timeout,
                timeControl,
                whiteTime,
                blackTime,
                lastTimestamp,
                readMoves(root.getAsJsonArray("moves")),
                readHistory(root),
                readChat(root)
        );
    }

    @Override
    public String serialize(Room room) {
        return gson.toJson(toJsonObject(room));
    }

    @Override
    public String serializeRooms(List<Room> rooms) {
        JsonArray array = new JsonArray();
        rooms.stream().map(this::toJsonObject).forEach(array::add);
        return gson.toJson(array);
    }

    public Room deserializeRoom(String raw) {
        JsonObject root = JsonParser.parseString(raw).getAsJsonObject();
        String black = root.has("blackPlayer") && !root.get("blackPlayer").isJsonNull()
                ? root.get("blackPlayer").getAsString()
                : null;
        return Room.restore(
                root.get("code").getAsString(),
                root.get("gameId").getAsString(),
                root.get("whitePlayer").getAsString(),
                black
        );
    }

    private JsonObject toJsonObject(Game game) {
        JsonObject root = new JsonObject();
        root.addProperty("id", game.id());
        root.addProperty("turn", game.position().turn().name());
        root.addProperty("state", game.state().name());
        root.addProperty("result", game.result().name());
        root.addProperty("drawReason", game.drawReason().name());
        root.addProperty("drawOfferedBy", game.drawOfferedBy().map(Color::name).orElse(null));
        root.addProperty("resignedBy", game.resignedBy().map(Color::name).orElse(null));
        root.addProperty("rematchRequestedBy", game.rematchRequestedBy().map(Color::name).orElse(null));
        root.addProperty("nextGameId", game.nextGameId().orElse(null));
        root.addProperty("inCheck", game.inCheck());
        root.addProperty("timeout", game.isTimeout());
        root.addProperty("timeControl", game.timeControl().name());
        root.addProperty("whiteTimeMillis", game.whiteTimeMillis());
        root.addProperty("blackTimeMillis", game.blackTimeMillis());
        root.addProperty("lastTurnTimestamp", game.lastTurnTimestamp());
        root.addProperty("halfMoveClock", game.position().halfMoveClock());
        root.addProperty("enPassant", game.position().enPassantSquare().map(Square::notation).orElse(null));
        root.add("castling", writeCastling(game.position().castlingRight()));
        root.add("board", writeBoard(game.position().board()));
        root.add("moves", writeMoves(game.moves()));
        root.add("positionHistory", writeHistory(game.positionHistory()));
        root.add("chat", writeChat(game.chatMessages()));
        return root;
    }

    private JsonArray writeChat(List<ChatMessage> messages) {
        JsonArray array = new JsonArray();
        messages.forEach(msg -> {
            JsonObject item = new JsonObject();
            item.addProperty("sender", msg.sender());
            item.addProperty("color", msg.color().name());
            item.addProperty("text", msg.text());
            item.addProperty("timestamp", msg.timestamp());
            array.add(item);
        });
        return array;
    }

    private List<ChatMessage> readChat(JsonObject root) {
        if (!root.has("chat")) {
            return List.of();
        }
        List<ChatMessage> messages = new ArrayList<>();
        root.getAsJsonArray("chat").forEach(element -> {
            JsonObject item = element.getAsJsonObject();
            messages.add(new ChatMessage(
                    item.get("sender").getAsString(),
                    Color.valueOf(item.get("color").getAsString()),
                    item.get("text").getAsString(),
                    item.get("timestamp").getAsLong()
            ));
        });
        return messages;
    }

    private JsonArray writeHistory(List<String> history) {
        JsonArray array = new JsonArray();
        history.forEach(array::add);
        return array;
    }

    private List<String> readHistory(JsonObject root) {
        if (!root.has("positionHistory")) {
            return List.of();
        }
        List<String> history = new ArrayList<>();
        root.getAsJsonArray("positionHistory").forEach(element -> history.add(element.getAsString()));
        return history;
    }

    private JsonObject writeCastling(CastlingRight right) {
        JsonObject json = new JsonObject();
        json.addProperty("wk", right.whiteKingSide());
        json.addProperty("wq", right.whiteQueenSide());
        json.addProperty("bk", right.blackKingSide());
        json.addProperty("bq", right.blackQueenSide());
        return json;
    }

    private CastlingRight readCastling(JsonObject root) {
        if (!root.has("castling")) return CastlingRight.all();
        JsonObject c = root.getAsJsonObject("castling");
        return new CastlingRight(
                c.get("wk").getAsBoolean(),
                c.get("wq").getAsBoolean(),
                c.get("bk").getAsBoolean(),
                c.get("bq").getAsBoolean()
        );
    }

    private JsonObject writeBoard(Board board) {
        JsonObject squares = new JsonObject();
        board.asMap().forEach((square, piece) -> {
            JsonObject item = new JsonObject();
            item.addProperty("type", piece.type().name());
            item.addProperty("color", piece.color().name());
            squares.add(square.notation(), item);
        });
        return squares;
    }

    private Board readBoard(JsonObject squares) {
        Map<Square, Piece> pieces = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : squares.entrySet()) {
            JsonObject item = entry.getValue().getAsJsonObject();
            pieces.put(
                    Square.from(entry.getKey()),
                    Piece.of(Piece.Type.valueOf(item.get("type").getAsString()), Color.valueOf(item.get("color").getAsString()))
            );
        }
        return Board.of(pieces);
    }

    private JsonArray writeMoves(List<Move> moves) {
        JsonArray array = new JsonArray();
        moves.forEach(move -> {
            JsonObject item = new JsonObject();
            item.addProperty("from", move.from().notation());
            item.addProperty("to", move.to().notation());
            item.addProperty("san", move.san());
            if (move.promotion() != null) {
                item.addProperty("promotion", move.promotion().name());
            }
            array.add(item);
        });
        return array;
    }

    private List<Move> readMoves(JsonArray array) {
        List<Move> moves = new ArrayList<>();
        array.forEach(element -> {
            JsonObject item = element.getAsJsonObject();
            String promotion = item.has("promotion") && !item.get("promotion").isJsonNull()
                    ? item.get("promotion").getAsString()
                    : null;
            Move parsed = Move.parse(item.get("from").getAsString(), item.get("to").getAsString(), promotion);
            moves.add(item.has("san") ? parsed.withSan(item.get("san").getAsString()) : parsed);
        });
        return moves;
    }

    private JsonObject toJsonObject(Room room) {
        JsonObject root = new JsonObject();
        root.addProperty("code", room.code());
        root.addProperty("gameId", room.gameId());
        root.addProperty("whitePlayer", room.whitePlayer());
        root.addProperty("blackPlayer", room.blackPlayer().orElse(null));
        return root;
    }
}