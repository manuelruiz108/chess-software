package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.ports.in.ListRoomsUseCase;
import software.ulpgc.chess.architecture.ports.out.Output;
import software.ulpgc.chess.architecture.ports.out.RoomSerializer;

public final class ListRoomsOperation implements Operation {
    private final Output output;
    private final ListRoomsUseCase listRooms;
    private final RoomSerializer serializer;

    public ListRoomsOperation(Output output, ListRoomsUseCase listRooms, RoomSerializer serializer) {
        this.output = output;
        this.listRooms = listRooms;
        this.serializer = serializer;
    }

    @Override
    public void execute() {
        output.status(200).send(serializer.serializeRooms(listRooms.execute()));
    }
}