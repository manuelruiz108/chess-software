package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.domain.MoveValidator;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class Game implements Iterable<Move> {
    private final String id;
    private final Position position;
    private final State state;
    private final boolean inCheck;
    private final List<Move> moves;

    private Game(String id, Position position, State state, boolean inCheck, List<Move> moves) {
        this.id = id;
        this.position = position;
        this.state = state;
        this.inCheck = inCheck;
        this.moves = List.copyOf(moves);
    }

    public static Game create(String id) {
        return new Game(id, Position.initial(), State.IN_PROGRESS, false, List.of());
    }

    public static Game restore(String id, Position position, State state, boolean inCheck, List<Move> moves) {
        return new Game(id, position, state, inCheck, moves);
    }

    public Game play(Move move, MoveValidator validator) {
        ensurePlayable(move, validator);
        Position nextPosition = position.advance(move);
        boolean nextInCheck = validator.isInCheck(nextPosition);
        boolean hasMoves = validator.hasLegalMoves(nextPosition);
        return append(move)
                .withPosition(nextPosition)
                .withInCheck(nextInCheck)
                .withState(hasMoves ? State.IN_PROGRESS : State.FINISHED);
    }

    private void ensurePlayable(Move move, MoveValidator validator) {
        if (state != State.IN_PROGRESS) {
            throw new IllegalArgumentException("La partida ya ha finalizado");
        }
        if (!validator.isValid(position, move)) {
            throw new IllegalArgumentException(inCheck
                    ? "Estás en jaque: debes mover para salvar al rey"
                    : "Movimiento inválido o deja a tu rey en jaque");
        }
    }

    public Game withPosition(Position next) {
        return new Game(id, next, state, inCheck, moves);
    }

    public Game withInCheck(boolean next) {
        return new Game(id, position, state, next, moves);
    }

    public Game withState(State next) {
        return new Game(id, position, state, inCheck, moves);
    }

    private Game append(Move move) {
        List<Move> updated = new ArrayList<>(moves);
        updated.add(move);
        return new Game(id, position, state, inCheck, updated);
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

    public boolean inCheck() {
        return inCheck;
    }

    public List<Move> moves() {
        return moves;
    }

    @Override
    public Iterator<Move> iterator() {
        return moves.iterator();
    }
}