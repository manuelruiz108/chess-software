package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.in.CheckTimeoutUseCase;
import software.ulpgc.chess.architecture.ports.out.GameSerializer;
import software.ulpgc.chess.architecture.ports.out.Input;
import software.ulpgc.chess.architecture.ports.out.Output;
import java.util.NoSuchElementException;

public final class TimeoutOperation implements Operation {
    private final Input input;
    private final Output output;
    private final CheckTimeoutUseCase checkTimeout;
    private final GameSerializer serializer;

    public TimeoutOperation(Input input, Output output, CheckTimeoutUseCase checkTimeout, GameSerializer serializer) {
        this.input = input;
        this.output = output;
        this.checkTimeout = checkTimeout;
        this.serializer = serializer;
    }

    @Override
    public void execute() {
        try {
            Game updated = checkTimeout.execute(input.param("code"));
            output.status(200).send(serializer.serialize(updated));
        } catch (NoSuchElementException e) {
            output.status(404).send("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}