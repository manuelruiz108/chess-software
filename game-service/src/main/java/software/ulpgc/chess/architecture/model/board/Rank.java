package software.ulpgc.chess.architecture.model.board;

public enum Rank {
    R1, R2, R3, R4, R5, R6, R7, R8;

    public static Rank fromChar(char symbol) {
        int index = symbol - '1';
        if (index < 0 || index >= values().length) {
            throw new IllegalArgumentException("Invalid rank: " + symbol);
        }
        return values()[index];
    }

    public int distanceTo(Rank other) {
        return other.ordinal() - ordinal();
    }

    public Rank shift(int delta) {
        int index = ordinal() + delta;
        if (index < 0 || index >= values().length) {
            throw new IllegalArgumentException("Rank out of bounds");
        }
        return values()[index];
    }
}