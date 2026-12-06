package software.ulpgc.chess.architecture.operations;

import software.ulpgc.chess.architecture.Operation;
import software.ulpgc.chess.architecture.ports.in.GetGameUseCase;
import software.ulpgc.chess.architecture.ports.in.GetHistoryUseCase;
import software.ulpgc.chess.architecture.ports.out.GameSerializer;
import software.ulpgc.chess.architecture.ports.out.Input;
import software.ulpgc.chess.architecture.ports.out.Output;
import java.util.NoSuchElementException;

public final class RetrieveGameOperation implements Operation {
    private final Input input;
    private final Output output;
    private final GetGameUseCase getGame;
    private final GetHistoryUseCase getHistory;
    private final GameSerializer serializer;

    public RetrieveGameOperation(
            Input input,
            Output output,
            GetGameUseCase getGame,
            GetHistoryUseCase getHistory,
            GameSerializer serializer) {
        this.input = input;
        this.output = output;
        this.getGame = getGame;
        this.getHistory = getHistory;
        this.serializer = serializer;
    }

    @Override
    public void execute() {
        try {
            String id = input.param("id");
            String payload = id == null
                    ? serializer.serializeGames(getHistory.execute())
                    : serializer.serialize(getGame.execute(id));
            output.status(200).send(payload);
        } catch (NoSuchElementException e) {
            output.status(404).send("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}