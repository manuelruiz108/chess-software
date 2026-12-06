package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.board.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class Game implements Iterable<Move> {
    public enum Result {
        ONGOING, WHITE_WINS, BLACK_WINS, DRAW
    }

    private final String id;
    private final Position position;
    private final State state;
    private final Result result;
    private final boolean inCheck;
    private final List<Move> moves;

    private Game(String id, Position position, State state, Result result, boolean inCheck, List<Move> moves) {
        this.id = id;
        this.position = position;
        this.state = state;
        this.result = result;
        this.inCheck = inCheck;
        this.moves = List.copyOf(moves);
    }

    public static Game create(String id) {
        return new Game(id, Position.initial(), State.IN_PROGRESS, Result.ONGOING, false, List.of());
    }

    public static Game restore(String id, Position position, State state, Result result, boolean inCheck, List<Move> moves) {
        return new Game(id, position, state, result, inCheck, moves);
    }

    public Game play(Move move, MoveValidator validator) {
        ensurePlayable(move, validator);
        Position nextPosition = position.advance(move);
        boolean nextInCheck = validator.isInCheck(nextPosition);
        boolean checkmate = validator.isCheckmate(nextPosition);
        boolean stalemate = validator.isStalemate(nextPosition);
        boolean finished = checkmate || stalemate;
        String san = software.ulpgc.chess.architecture.domain.AlgebraicNotation
                .format(position, move, validator, nextInCheck, checkmate);
        return append(move.withSan(san))
                .withPosition(nextPosition)
                .withInCheck(nextInCheck)
                .withState(finished ? State.FINISHED : State.IN_PROGRESS)
                .withResult(resolveResult(checkmate, stalemate, nextPosition.turn()));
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

    private Result resolveResult(boolean checkmate, boolean stalemate, Color nextTurn) {
        if (checkmate) {
            return nextTurn == Color.WHITE ? Result.BLACK_WINS : Result.WHITE_WINS;
        }
        return stalemate ? Result.DRAW : Result.ONGOING;
    }

    public Game withPosition(Position next) {
        return new Game(id, next, state, result, inCheck, moves);
    }

    public Game withInCheck(boolean next) {
        return new Game(id, position, state, result, next, moves);
    }

    public Game withState(State next) {
        return new Game(id, position, next, result, inCheck, moves);
    }

    public Game withResult(Result next) {
        return new Game(id, position, state, next, inCheck, moves);
    }

    private Game append(Move move) {
        List<Move> updated = new ArrayList<>(moves);
        updated.add(move);
        return new Game(id, position, state, result, inCheck, updated);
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

    public Result result() {
        return result;
    }

    public boolean inCheck() {
        return inCheck;
    }

    public boolean isCheckmate() {
        return state == State.FINISHED && inCheck;
    }

    public List<Move> moves() {
        return moves;
    }

    @Override
    public Iterator<Move> iterator() {
        return moves.iterator();
    }
}