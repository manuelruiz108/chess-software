package software.ulpgc.chess.client.architecture.ai;

public enum AiDifficulty {
    EASY("IA Fácil", 1, 140),
    MEDIUM("IA Medio", 2, 25),
    HARD("IA Difícil", 3, 10);

    private final String label;
    private final int searchDepth;
    private final int randomnessWindow;

    AiDifficulty(String label, int searchDepth, int randomnessWindow) {
        this.label = label;
        this.searchDepth = searchDepth;
        this.randomnessWindow = randomnessWindow;
    }

    public String label() {
        return label;
    }

    public int searchDepth() {
        return searchDepth;
    }

    public int randomnessWindow() {
        return randomnessWindow;
    }

    @Override
    public String toString() {
        return label;
    }
}