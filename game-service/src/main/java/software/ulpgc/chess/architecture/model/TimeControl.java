package software.ulpgc.chess.architecture.model;

import java.util.Arrays;

public enum TimeControl {
    ONE_MINUTE("1 min (Bullet)", 60_000L, 0L),
    ONE_PLUS_ONE("1+1 (Bullet)", 60_000L, 1_000L),
    THREE_MINUTES("3 min (Blitz)", 180_000L, 0L),
    THREE_PLUS_TWO("3+2 (Blitz)", 180_000L, 2_000L),
    FIVE_MINUTES("5 min (Blitz)", 300_000L, 0L),
    FIVE_PLUS_THREE("5+3 (Blitz)", 300_000L, 3_000L),
    TEN_MINUTES("10 min (Rápida)", 600_000L, 0L),
    TEN_PLUS_FIVE("10+5 (Rápida)", 600_000L, 5_000L),
    FIFTEEN_PLUS_TEN("15+10 (Rápida)", 900_000L, 10_000L);

    private final String label;
    private final long initialMillis;
    private final long incrementMillis;

    TimeControl(String label, long initialMillis, long incrementMillis) {
        this.label = label;
        this.initialMillis = initialMillis;
        this.incrementMillis = incrementMillis;
    }

    public String label() {
        return label;
    }

    public long initialMillis() {
        return initialMillis;
    }

    public long incrementMillis() {
        return incrementMillis;
    }

    public static TimeControl parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return FIVE_MINUTES;
        }
        return Arrays.stream(values())
                .filter(tc -> tc.name().equalsIgnoreCase(raw.trim()) || tc.label.equalsIgnoreCase(raw.trim()))
                .findFirst()
                .orElse(FIVE_MINUTES);
    }

    @Override
    public String toString() {
        return label;
    }
}