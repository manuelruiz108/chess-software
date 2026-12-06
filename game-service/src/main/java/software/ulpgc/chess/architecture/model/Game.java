package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.domain.AlgebraicNotation;
import software.ulpgc.chess.architecture.domain.DrawDetector;
import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.board.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

public final class Game implements Iterable<Move> {
    public enum Result {
        ONGOING, WHITE_WINS, BLACK_WINS, DRAW
    }

    public enum DrawReason {
        NONE, STALEMATE, INSUFFICIENT_MATERIAL, THREEFOLD_REPETITION, FIFTY_MOVE_RULE, AGREEMENT
    }

    private final String id;
    private final Position position;
    private final State state;
    private final Result result;
    private final DrawReason drawReason;
    private final Color drawOfferedBy;
    private final boolean inCheck;
    private final List<Move> moves;
    private final List<String> positionHistory;

    private Game(
            String id,
            Position position,
            State state,
            Result result,
            DrawReason drawReason,
            Color drawOfferedBy,
            boolean inCheck,
            List<Move> moves,
            List<String> positionHistory) {
        this.id = id;
        this.position = position;
        this.state = state;
        this.result = result;
        this.drawReason = drawReason;
        this.drawOfferedBy = drawOfferedBy;
        this.inCheck = inCheck;
        this.moves = List.copyOf(moves);
        this.positionHistory = List.copyOf(positionHistory);
    }

    public static Game create(String id) {
        Position initial = Position.initial();
        return new Game(
                id,
                initial,
                State.IN_PROGRESS,
                Result.ONGOING,
                DrawReason.NONE,
                null,
                false,
                List.of(),
                List.of(initial.repetitionKey())
        );
    }

    public static Game restore(
            String id,
            Position position,
            State state,
            Result result,
            DrawReason drawReason,
            Color drawOfferedBy,
            boolean inCheck,
            List<Move> moves,
            List<String> positionHistory) {
        List<String> history = positionHistory.isEmpty() ? List.of(position.repetitionKey()) : positionHistory;
        return new Game(id, position, state, result, drawReason, drawOfferedBy, inCheck, moves, history);
    }

    public Game play(Move move, MoveValidator validator) {
        ensurePlayable(move, validator);
        Position nextPosition = position.advance(move);
        List<String> nextHistory = appendHistory(nextPosition.repetitionKey());
        boolean nextInCheck = validator.isInCheck(nextPosition);
        boolean checkmate = validator.isCheckmate(nextPosition);
        Optional<DrawReason> automaticDraw = checkmate
                ? Optional.empty()
                : DrawDetector.detect(nextPosition, nextHistory, validator.isStalemate(nextPosition));
        boolean finished = checkmate || automaticDraw.isPresent();
        String san = AlgebraicNotation.format(position, move, validator, nextInCheck, checkmate);
        return append(move.withSan(san))
                .withPosition(nextPosition)
                .withPositionHistory(nextHistory)
                .withDrawOfferedBy(null)
                .withInCheck(nextInCheck)
                .withState(finished ? State.FINISHED : State.IN_PROGRESS)
                .withResult(resolveResult(checkmate, automaticDraw.isPresent(), nextPosition.turn()))
                .withDrawReason(automaticDraw.orElse(DrawReason.NONE));
    }

    public Game offerDraw(Color sender) {
        if (state != State.IN_PROGRESS) {
            throw new IllegalStateException("La partida ya ha finalizado");
        }
        if (drawOfferedBy != null && drawOfferedBy != sender) {
            return withDrawOfferedBy(null)
                    .withState(State.FINISHED)
                    .withResult(Result.DRAW)
                    .withDrawReason(DrawReason.AGREEMENT);
        }
        return withDrawOfferedBy(sender);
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

    private Result resolveResult(boolean checkmate, boolean draw, Color nextTurn) {
        if (checkmate) {
            return nextTurn == Color.WHITE ? Result.BLACK_WINS : Result.WHITE_WINS;
        }
        return draw ? Result.DRAW : Result.ONGOING;
    }

    private List<String> appendHistory(String key) {
        List<String> updated = new ArrayList<>(positionHistory);
        updated.add(key);
        return updated;
    }

    public Game withPosition(Position next) {
        return new Game(id, next, state, result, drawReason, drawOfferedBy, inCheck, moves, positionHistory);
    }

    public Game withPositionHistory(List<String> next) {
        return new Game(id, position, state, result, drawReason, drawOfferedBy, inCheck, moves, next);
    }

    public Game withDrawOfferedBy(Color next) {
        return new Game(id, position, state, result, drawReason, next, inCheck, moves, positionHistory);
    }

    public Game withInCheck(boolean next) {
        return new Game(id, position, state, result, drawReason, drawOfferedBy, next, moves, positionHistory);
    }

    public Game withState(State next) {
        return new Game(id, position, next, result, drawReason, drawOfferedBy, inCheck, moves, positionHistory);
    }

    public Game withResult(Result next) {
        return new Game(id, position, state, next, drawReason, drawOfferedBy, inCheck, moves, positionHistory);
    }

    public Game withDrawReason(DrawReason next) {
        return new Game(id, position, state, result, next, drawOfferedBy, inCheck, moves, positionHistory);
    }

    private Game append(Move move) {
        List<Move> updated = new ArrayList<>(moves);
        updated.add(move);
        return new Game(id, position, state, result, drawReason, drawOfferedBy, inCheck, updated, positionHistory);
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

    public DrawReason drawReason() {
        return drawReason;
    }

    public Optional<Color> drawOfferedBy() {
        return Optional.ofNullable(drawOfferedBy);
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

    public List<String> positionHistory() {
        return positionHistory;
    }

    @Override
    public Iterator<Move> iterator() {
        return moves.iterator();
    }
}