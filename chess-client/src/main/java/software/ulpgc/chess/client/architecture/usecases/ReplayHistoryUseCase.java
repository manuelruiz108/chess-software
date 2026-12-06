package software.ulpgc.chess.client.architecture.usecases;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import java.util.ArrayList;
import java.util.List;

public final class ReplayHistoryUseCase {
    private final List<Board> snapshots;
    private final List<Move> moves;
    private int index;

    private ReplayHistoryUseCase(List<Board> snapshots, List<Move> moves) {
        this.snapshots = snapshots;
        this.moves = moves;
        this.index = 0;
    }

    public static ReplayHistoryUseCase of(Game game) {
        List<Board> frames = new ArrayList<>();
        Board current = Board.standard();
        frames.add(current);
        for (Move move : game) {
            current = current.move(move);
            frames.add(current);
        }
        return new ReplayHistoryUseCase(List.copyOf(frames), game.moves());
    }

    public ReplayHistoryUseCase stepFirst() {
        index = 0;
        return this;
    }

    public ReplayHistoryUseCase stepBackward() {
        if (index > 0) index--;
        return this;
    }

    public ReplayHistoryUseCase stepForward() {
        if (index + 1 < snapshots.size()) index++;
        return this;
    }

    public ReplayHistoryUseCase stepLast() {
        index = snapshots.size() - 1;
        return this;
    }

    public Board board() {
        return snapshots.get(index);
    }

    public String statusText() {
        String moveLabel = index == 0
                ? "Posición inicial"
                : moves.get(index - 1).from().notation() + " -> " + moves.get(index - 1).to().notation();
        return "Jugada " + index + " / " + (snapshots.size() - 1) + " (" + moveLabel + ")";
    }
}