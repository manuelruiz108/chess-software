package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.ports.in.PlayMoveUseCase;
import software.ulpgc.chess.architecture.ports.out.GameSerializer;
import software.ulpgc.chess.architecture.ports.out.Input;
import software.ulpgc.chess.architecture.ports.out.Output;
import java.util.NoSuchElementException;

public final class UpdateGameOperation implements Operation {
    private final Input input;
    private final Output output;
    private final PlayMoveUseCase playMove;
    private final GameSerializer serializer;

    public UpdateGameOperation(Input input, Output output, PlayMoveUseCase playMove, GameSerializer serializer) {
        this.input = input;
        this.output = output;
        this.playMove = playMove;
        this.serializer = serializer;
    }

    @Override
    public void execute() {
        try {
            Move move = Move.parse(input.param("from"), input.param("to"), input.param("promotion"));
            Game updated = playMove.execute(input.param("code"), input.param("player"), move);
            output.status(200).send(serializer.serialize(updated));
        } catch (NoSuchElementException e) {
            output.status(404).send(errorJson(e.getMessage()));
        } catch (IllegalStateException e) {
            output.status(403).send(errorJson(e.getMessage()));
        } catch (IllegalArgumentException e) {
            output.status(422).send(errorJson(e.getMessage()));
        }
    }

    private String errorJson(String message) {
        return "{\"error\":\"" + message + "\"}";
    }
}