package software.ulpgc.chess.architecture.model;

public enum TimeControl {
    ONE_MINUTE(60_000L, "1 min (Bullet)"),
    FIVE_MINUTES(300_000L, "5 min (Blitz)"),
    TEN_MINUTES(600_000L, "10 min (Rápida)");

    private final long initialMillis;
    private final String label;

    TimeControl(long initialMillis, String label) {
        this.initialMillis = initialMillis;
        this.label = label;
    }

    public long initialMillis() {
        return initialMillis;
    }

    public String label() {
        return label;
    }

    public static TimeControl parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return FIVE_MINUTES;
        }
        return switch (raw.trim().toUpperCase()) {
            case "1", "1M", "ONE_MINUTE", "BULLET" -> ONE_MINUTE;
            case "10", "10M", "TEN_MINUTES", "RAPID" -> TEN_MINUTES;
            default -> FIVE_MINUTES;
        };
    }

    @Override
    public String toString() {
        return label;
    }
}