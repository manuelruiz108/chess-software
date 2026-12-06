package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.board.Piece;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class Game implements Iterable<Move> {
    private final String id;
    private final Position position;
    private final State state;
    private final List<Move> moves;

    private Game(String id, Position position, State state, List<Move> moves) {
        this.id = id;
        this.position = position;
        this.state = state;
        this.moves = List.copyOf(moves);
    }

    public static Game create(String id) {
        return new Game(id, Position.initial(), State.IN_PROGRESS, List.of());
    }

    public static Game restore(String id, Position position, State state, List<Move> moves) {
        return new Game(id, position, state, moves);
    }

    public Game play(Move move, MoveValidator validator) {
        if (state != State.IN_PROGRESS || !validator.isValid(position, move)) {
            throw new IllegalArgumentException("Invalid move");
        }
        boolean kingCaptured = position.pieceAt(move.to()).map(Piece::isKing).orElse(false);
        return append(move)
                .withPosition(position.advance(move))
                .withState(kingCaptured ? State.FINISHED : State.IN_PROGRESS);
    }

    public Game withPosition(Position next) {
        return new Game(id, next, state, moves);
    }

    public Game withState(State next) {
        return new Game(id, position, next, moves);
    }

    private Game append(Move move) {
        List<Move> updated = new ArrayList<>(moves);
        updated.add(move);
        return new Game(id, position, state, updated);
    }

    public String id() {
        return id;
    }

    public Position position() {
        return position;
    }

    public State state() {
        return state;
    }

    public List<Move> moves() {
        return moves;
    }

    @Override
    public Iterator<Move> iterator() {
        return moves.iterator();
    }
}