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
    private final Color resignedBy;
    private final Color rematchRequestedBy;
    private final String nextGameId;
    private final boolean inCheck;
    private final boolean timeout;
    private final TimeControl timeControl;
    private final long whiteTimeMillis;
    private final long blackTimeMillis;
    private final long lastTurnTimestamp;
    private final List<Move> moves;
    private final List<String> positionHistory;
    private final List<ChatMessage> chatMessages;

    private Game(
            String id,
            Position position,
            State state,
            Result result,
            DrawReason drawReason,
            Color drawOfferedBy,
            Color resignedBy,
            Color rematchRequestedBy,
            String nextGameId,
            boolean inCheck,
            boolean timeout,
            TimeControl timeControl,
            long whiteTimeMillis,
            long blackTimeMillis,
            long lastTurnTimestamp,
            List<Move> moves,
            List<String> positionHistory,
            List<ChatMessage> chatMessages) {
        this.id = id;
        this.position = position;
        this.state = state;
        this.result = result;
        this.drawReason = drawReason;
        this.drawOfferedBy = drawOfferedBy;
        this.resignedBy = resignedBy;
        this.rematchRequestedBy = rematchRequestedBy;
        this.nextGameId = nextGameId;
        this.inCheck = inCheck;
        this.timeout = timeout;
        this.timeControl = timeControl;
        this.whiteTimeMillis = whiteTimeMillis;
        this.blackTimeMillis = blackTimeMillis;
        this.lastTurnTimestamp = lastTurnTimestamp;
        this.moves = List.copyOf(moves);
        this.positionHistory = List.copyOf(positionHistory);
        this.chatMessages = List.copyOf(chatMessages);
    }

    public static Game create(String id) {
        return create(id, TimeControl.FIVE_MINUTES);
    }

    public static Game create(String id, TimeControl timeControl) {
        TimeControl control = timeControl == null ? TimeControl.FIVE_MINUTES : timeControl;
        Position initial = Position.initial();
        return new Game(
                id, initial, State.IN_PROGRESS, Result.ONGOING, DrawReason.NONE,
                null, null, null, null, false, false,
                control, control.initialMillis(), control.initialMillis(), 0L,
                List.of(), List.of(initial.repetitionKey()), List.of()
        );
    }

    public static Game restore(
            String id,
            Position position,
            State state,
            Result result,
            DrawReason drawReason,
            Color drawOfferedBy,
            Color resignedBy,
            Color rematchRequestedBy,
            String nextGameId,
            boolean inCheck,
            boolean timeout,
            TimeControl timeControl,
            long whiteTimeMillis,
            long blackTimeMillis,
            long lastTurnTimestamp,
            List<Move> moves,
            List<String> positionHistory,
            List<ChatMessage> chatMessages) {
        TimeControl control = timeControl == null ? TimeControl.FIVE_MINUTES : timeControl;
        List<String> history = positionHistory.isEmpty() ? List.of(position.repetitionKey()) : positionHistory;
        return new Game(
                id, position, state, result, drawReason, drawOfferedBy,
                resignedBy, rematchRequestedBy, nextGameId, inCheck, timeout,
                control, whiteTimeMillis, blackTimeMillis, lastTurnTimestamp,
                moves, history, chatMessages
        );
    }

    public Game startClock(long nowMillis) {
        if (state != State.IN_PROGRESS || lastTurnTimestamp > 0L) {
            return this;
        }
        return withClock(whiteTimeMillis, blackTimeMillis, nowMillis);
    }

    public Game checkTimeout(long nowMillis) {
        if (state != State.IN_PROGRESS || lastTurnTimestamp <= 0L) {
            return this;
        }
        long remWhite = remainingWhiteMillis(nowMillis);
        long remBlack = remainingBlackMillis(nowMillis);
        if (position.turn() == Color.WHITE && remWhite == 0L) {
            return finishByTimeout(Result.BLACK_WINS, 0L, remBlack, nowMillis);
        }
        if (position.turn() == Color.BLACK && remBlack == 0L) {
            return finishByTimeout(Result.WHITE_WINS, remWhite, 0L, nowMillis);
        }
        return this;
    }

    public Game play(Move move, MoveValidator validator) {
        return play(move, validator, System.currentTimeMillis());
    }

    public Game play(Move move, MoveValidator validator, long nowMillis) {
        ensurePlayable(move, validator);
        Game timedOut = checkTimeout(nowMillis);
        if (timedOut.state() == State.FINISHED) {
            return timedOut;
        }
        Position nextPosition = position.advance(move);
        List<String> nextHistory = appendHistory(nextPosition.repetitionKey());
        boolean nextInCheck = validator.isInCheck(nextPosition);
        boolean checkmate = validator.isCheckmate(nextPosition);
        Optional<DrawReason> automaticDraw = checkmate
                ? Optional.empty()
                : DrawDetector.detect(nextPosition, nextHistory, validator.isStalemate(nextPosition));
        boolean finished = checkmate || automaticDraw.isPresent();
        long increment = (!finished && lastTurnTimestamp > 0L) ? timeControl.incrementMillis() : 0L;
        long nextWhiteMillis = remainingWhiteMillis(nowMillis) + (position.turn() == Color.WHITE ? increment : 0L);
        long nextBlackMillis = remainingBlackMillis(nowMillis) + (position.turn() == Color.BLACK ? increment : 0L);
        String san = AlgebraicNotation.format(position, move, validator, nextInCheck, checkmate);
        return append(move.withSan(san))
                .withPosition(nextPosition)
                .withPositionHistory(nextHistory)
                .withDrawOfferedBy(null)
                .withInCheck(nextInCheck)
                .withClock(nextWhiteMillis, nextBlackMillis, nowMillis)
                .withState(finished ? State.FINISHED : State.IN_PROGRESS)
                .withResult(resolveResult(checkmate, automaticDraw.isPresent(), nextPosition.turn()))
                .withDrawReason(automaticDraw.orElse(DrawReason.NONE));
    }

    public Game offerDraw(Color sender) {
        if (state != State.IN_PROGRESS) {
            throw new IllegalStateException("La partida ya ha finalizado");
        }
        long now = System.currentTimeMillis();
        Game timedOut = checkTimeout(now);
        if (timedOut.state() == State.FINISHED) {
            return timedOut;
        }
        if (drawOfferedBy != null && drawOfferedBy != sender) {
            return withDrawOfferedBy(null)
                    .withClock(remainingWhiteMillis(now), remainingBlackMillis(now), now)
                    .withState(State.FINISHED)
                    .withResult(Result.DRAW)
                    .withDrawReason(DrawReason.AGREEMENT);
        }
        return withDrawOfferedBy(sender);
    }

    public Game resign(Color loser) {
        if (state != State.IN_PROGRESS) {
            throw new IllegalStateException("La partida ya ha finalizado");
        }
        long now = System.currentTimeMillis();
        Result winner = loser == Color.WHITE ? Result.BLACK_WINS : Result.WHITE_WINS;
        return new Game(
                id, position, State.FINISHED, winner, DrawReason.NONE, null,
                loser, rematchRequestedBy, nextGameId, inCheck, false, timeControl,
                remainingWhiteMillis(now), remainingBlackMillis(now), now,
                moves, positionHistory, chatMessages
        );
    }

    public Game requestRematch(Color sender) {
        if (state != State.FINISHED) {
            throw new IllegalStateException("Solo puedes pedir revancha al terminar la partida");
        }
        return new Game(
                id, position, state, result, drawReason, drawOfferedBy,
                resignedBy, sender, nextGameId, inCheck, timeout, timeControl,
                whiteTimeMillis, blackTimeMillis, lastTurnTimestamp,
                moves, positionHistory, chatMessages
        );
    }

    public Game linkNextGame(String newGameId) {
        return new Game(
                id, position, state, result, drawReason, drawOfferedBy,
                resignedBy, null, newGameId, inCheck, timeout, timeControl,
                whiteTimeMillis, blackTimeMillis, lastTurnTimestamp,
                moves, positionHistory, chatMessages
        );
    }

    public Game sendMessage(String sender, Color color, String text) {
        ChatMessage message = ChatMessage.of(sender, color, text, System.currentTimeMillis());
        List<ChatMessage> updated = new ArrayList<>(chatMessages);
        updated.add(message);
        return new Game(
                id, position, state, result, drawReason, drawOfferedBy,
                resignedBy, rematchRequestedBy, nextGameId, inCheck, timeout, timeControl,
                whiteTimeMillis, blackTimeMillis, lastTurnTimestamp,
                moves, positionHistory, updated
        );
    }

    public long remainingWhiteMillis(long nowMillis) {
        if (state != State.IN_PROGRESS || lastTurnTimestamp <= 0L || position.turn() != Color.WHITE) {
            return whiteTimeMillis;
        }
        long elapsed = Math.max(0L, nowMillis - lastTurnTimestamp);
        return Math.max(0L, whiteTimeMillis - elapsed);
    }

    public long remainingBlackMillis(long nowMillis) {
        if (state != State.IN_PROGRESS || lastTurnTimestamp <= 0L || position.turn() != Color.BLACK) {
            return blackTimeMillis;
        }
        long elapsed = Math.max(0L, nowMillis - lastTurnTimestamp);
        return Math.max(0L, blackTimeMillis - elapsed);
    }

    private Game finishByTimeout(Result winner, long whiteLeft, long blackLeft, long nowMillis) {
        return new Game(
                id, position, State.FINISHED, winner, DrawReason.NONE, null,
                null, rematchRequestedBy, nextGameId, inCheck, true, timeControl,
                whiteLeft, blackLeft, nowMillis, moves, positionHistory, chatMessages
        );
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

    public Game withClock(long nextWhiteMillis, long nextBlackMillis, long nextTimestamp) {
        return new Game(
                id, position, state, result, drawReason, drawOfferedBy,
                resignedBy, rematchRequestedBy, nextGameId, inCheck, timeout, timeControl,
                nextWhiteMillis, nextBlackMillis, nextTimestamp, moves, positionHistory, chatMessages
        );
    }

    public Game withPosition(Position next) {
        return new Game(id, next, state, result, drawReason, drawOfferedBy, resignedBy, rematchRequestedBy, nextGameId, inCheck, timeout, timeControl, whiteTimeMillis, blackTimeMillis, lastTurnTimestamp, moves, positionHistory, chatMessages);
    }

    public Game withPositionHistory(List<String> next) {
        return new Game(id, position, state, result, drawReason, drawOfferedBy, resignedBy, rematchRequestedBy, nextGameId, inCheck, timeout, timeControl, whiteTimeMillis, blackTimeMillis, lastTurnTimestamp, moves, next, chatMessages);
    }

    public Game withDrawOfferedBy(Color next) {
        return new Game(id, position, state, result, drawReason, next, resignedBy, rematchRequestedBy, nextGameId, inCheck, timeout, timeControl, whiteTimeMillis, blackTimeMillis, lastTurnTimestamp, moves, positionHistory, chatMessages);
    }

    public Game withInCheck(boolean next) {
        return new Game(id, position, state, result, drawReason, drawOfferedBy, resignedBy, rematchRequestedBy, nextGameId, next, timeout, timeControl, whiteTimeMillis, blackTimeMillis, lastTurnTimestamp, moves, positionHistory, chatMessages);
    }

    public Game withState(State next) {
        return new Game(id, position, next, result, drawReason, drawOfferedBy, resignedBy, rematchRequestedBy, nextGameId, inCheck, timeout, timeControl, whiteTimeMillis, blackTimeMillis, lastTurnTimestamp, moves, positionHistory, chatMessages);
    }

    public Game withResult(Result next) {
        return new Game(id, position, state, next, drawReason, drawOfferedBy, resignedBy, rematchRequestedBy, nextGameId, inCheck, timeout, timeControl, whiteTimeMillis, blackTimeMillis, lastTurnTimestamp, moves, positionHistory, chatMessages);
    }

    public Game withDrawReason(DrawReason next) {
        return new Game(id, position, state, result, next, drawOfferedBy, resignedBy, rematchRequestedBy, nextGameId, inCheck, timeout, timeControl, whiteTimeMillis, blackTimeMillis, lastTurnTimestamp, moves, positionHistory, chatMessages);
    }

    private Game append(Move move) {
        List<Move> updated = new ArrayList<>(moves);
        updated.add(move);
        return new Game(id, position, state, result, drawReason, drawOfferedBy, resignedBy, rematchRequestedBy, nextGameId, inCheck, timeout, timeControl, whiteTimeMillis, blackTimeMillis, lastTurnTimestamp, updated, positionHistory, chatMessages);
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

    public Optional<Color> resignedBy() {
        return Optional.ofNullable(resignedBy);
    }

    public Optional<Color> rematchRequestedBy() {
        return Optional.ofNullable(rematchRequestedBy);
    }

    public Optional<String> nextGameId() {
        return Optional.ofNullable(nextGameId);
    }

    public boolean inCheck() {
        return inCheck;
    }

    public boolean isTimeout() {
        return timeout;
    }

    public boolean isResignation() {
        return resignedBy != null;
    }

    public boolean isCheckmate() {
        return state == State.FINISHED && inCheck && !timeout && resignedBy == null;
    }

    public TimeControl timeControl() {
        return timeControl;
    }

    public long whiteTimeMillis() {
        return whiteTimeMillis;
    }

    public long blackTimeMillis() {
        return blackTimeMillis;
    }

    public long lastTurnTimestamp() {
        return lastTurnTimestamp;
    }

    public List<Move> moves() {
        return moves;
    }

    public List<String> positionHistory() {
        return positionHistory;
    }

    public List<ChatMessage> chatMessages() {
        return chatMessages;
    }

    @Override
    public Iterator<Move> iterator() {
        return moves.iterator();
    }
}