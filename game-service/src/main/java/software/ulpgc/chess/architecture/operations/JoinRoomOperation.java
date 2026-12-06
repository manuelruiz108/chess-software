package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.in.JoinRoomUseCase;
import software.ulpgc.chess.architecture.ports.out.Input;
import software.ulpgc.chess.architecture.ports.out.Output;
import software.ulpgc.chess.architecture.ports.out.RoomSerializer;
import java.util.NoSuchElementException;

public final class JoinRoomOperation implements Operation {
    private final Input input;
    private final Output output;
    private final JoinRoomUseCase joinRoom;
    private final RoomSerializer serializer;

    public JoinRoomOperation(Input input, Output output, JoinRoomUseCase joinRoom, RoomSerializer serializer) {
        this.input = input;
        this.output = output;
        this.joinRoom = joinRoom;
        this.serializer = serializer;
    }

    @Override
    public void execute() {
        try {
            Room room = joinRoom.execute(input.param("code"), input.param("player"));
            output.status(200).send(serializer.serialize(room));
        } catch (NoSuchElementException e) {
            output.status(404).send(errorJson(e.getMessage()));
        } catch (IllegalStateException e) {
            output.status(409).send(errorJson(e.getMessage()));
        } catch (IllegalArgumentException e) {
            output.status(400).send(errorJson(e.getMessage()));
        }
    }

    private String errorJson(String message) {
        return "{\"error\":\"" + message + "\"}";
    }
}