package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.TimeControl;
import software.ulpgc.chess.architecture.ports.in.CreateRoomUseCase;
import software.ulpgc.chess.architecture.ports.out.Input;
import software.ulpgc.chess.architecture.ports.out.Output;
import software.ulpgc.chess.architecture.ports.out.RoomSerializer;

public final class CreateRoomOperation implements Operation {
    private final Input input;
    private final Output output;
    private final CreateRoomUseCase createRoom;
    private final RoomSerializer serializer;

    public CreateRoomOperation(Input input, Output output, CreateRoomUseCase createRoom, RoomSerializer serializer) {
        this.input = input;
        this.output = output;
        this.createRoom = createRoom;
        this.serializer = serializer;
    }

    @Override
    public void execute() {
        try {
            TimeControl control = TimeControl.parse(input.param("timeControl"));
            Room created = createRoom.execute(input.param("player"), control);
            output.status(201).send(serializer.serialize(created));
        } catch (IllegalArgumentException e) {
            output.status(400).send("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}