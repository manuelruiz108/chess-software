package software.ulpgc.chess.architecture.model.board;

public enum File {
    A, B, C, D, E, F, G, H;

    public static File fromChar(char symbol) {
        int index = Character.toUpperCase(symbol) - 'A';
        if (index < 0 || index >= values().length) {
            throw new IllegalArgumentException("Invalid file: " + symbol);
        }
        return values()[index];
    }

    public int distanceTo(File other) {
        return other.ordinal() - ordinal();
    }

    public File shift(int delta) {
        int index = ordinal() + delta;
        if (index < 0 || index >= values().length) {
            throw new IllegalArgumentException("File out of bounds");
        }
        return values()[index];
    }
}