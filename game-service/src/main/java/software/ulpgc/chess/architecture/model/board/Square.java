package software.ulpgc.chess.architecture.model.board;

public record Square(File file, Rank rank) {
    public static Square of(File file, Rank rank) {
        return new Square(file, rank);
    }

    public static Square from(String algebraic) {
        if (algebraic == null || algebraic.length() != 2) {
            throw new IllegalArgumentException("Invalid square: " + algebraic);
        }
        return new Square(File.fromChar(algebraic.charAt(0)), Rank.fromChar(algebraic.charAt(1)));
    }

    public Square shift(int fileDelta, int rankDelta) {
        return new Square(file.shift(fileDelta), rank.shift(rankDelta));
    }

    public int fileDeltaTo(Square target) {
        return file.distanceTo(target.file());
    }

    public int rankDeltaTo(Square target) {
        return rank.distanceTo(target.rank());
    }

    public String notation() {
        return file.name().toLowerCase() + (rank.ordinal() + 1);
    }
}