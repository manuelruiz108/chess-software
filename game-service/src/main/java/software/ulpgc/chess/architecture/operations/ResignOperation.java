package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.in.ResignGameUseCase;
import software.ulpgc.chess.architecture.ports.out.GameSerializer;
import software.ulpgc.chess.architecture.ports.out.Input;
import software.ulpgc.chess.architecture.ports.out.Output;
import java.util.NoSuchElementException;

public final class ResignOperation implements Operation {
    private final Input input;
    private final Output output;
    private final ResignGameUseCase resignGame;
    private final GameSerializer serializer;

    public ResignOperation(Input input, Output output, ResignGameUseCase resignGame, GameSerializer serializer) {
        this.input = input;
        this.output = output;
        this.resignGame = resignGame;
        this.serializer = serializer;
    }

    @Override
    public void execute() {
        try {
            Game updated = resignGame.execute(input.param("code"), input.param("player"));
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