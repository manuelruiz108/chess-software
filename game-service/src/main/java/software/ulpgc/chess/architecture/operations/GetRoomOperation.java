package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.in.GetRoomUseCase;
import software.ulpgc.chess.architecture.ports.out.Input;
import software.ulpgc.chess.architecture.ports.out.Output;
import software.ulpgc.chess.architecture.ports.out.RoomSerializer;
import java.util.NoSuchElementException;

public final class GetRoomOperation implements Operation {
    private final Input input;
    private final Output output;
    private final GetRoomUseCase getRoom;
    private final RoomSerializer serializer;

    public GetRoomOperation(Input input, Output output, GetRoomUseCase getRoom, RoomSerializer serializer) {
        this.input = input;
        this.output = output;
        this.getRoom = getRoom;
        this.serializer = serializer;
    }

    @Override
    public void execute() {
        try {
            Room room = getRoom.execute(input.param("code"));
            output.status(200).send(serializer.serialize(room));
        } catch (NoSuchElementException e) {
            output.status(404).send("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}