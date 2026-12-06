package software.ulpgc.chess.client.infrastructure.adapters.ui;

import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;

public final class ChessBoardPanel extends JPanel {
    private static final java.awt.Color LIGHT_SQUARE = new java.awt.Color(240, 217, 181);
    private static final java.awt.Color DARK_SQUARE = new java.awt.Color(181, 136, 99);
    private static final java.awt.Color SELECTED_SQUARE = new java.awt.Color(130, 151, 105);
    private static final java.awt.Color CHECK_SQUARE = new java.awt.Color(220, 53, 69);

    private final Map<Square, JButton> buttons = new HashMap<>();
    private final BiConsumer<Square, Square> onMoveSelected;
    private final boolean interactive;
    private boolean playable;
    private Square selected;

    public ChessBoardPanel(BiConsumer<Square, Square> onMoveSelected, boolean interactive) {
        this.onMoveSelected = onMoveSelected;
        this.interactive = interactive;
        this.playable = interactive;
        setLayout(new GridLayout(8, 8));
        setPreferredSize(new Dimension(520, 520));
        buildSquares();
        render(Board.standard());
    }

    public void setPlayable(boolean playable) {
        this.playable = interactive && playable;
        if (!this.playable) {
            clearSelection();
        }
    }

    public void render(Board board) {
        render(board, false, Color.WHITE);
    }

    public void render(Board board, boolean inCheck, Color turn) {
        Optional<Square> checkedKing = inCheck ? board.findKing(turn) : Optional.empty();
        buttons.forEach((square, button) -> {
            button.setText(board.pieceAt(square).map(this::glyphOf).orElse(""));
            button.setBackground(resolveBackground(square, checkedKing));
        });
    }

    private java.awt.Color resolveBackground(Square square, Optional<Square> checkedKing) {
        if (checkedKing.map(square::equals).orElse(false)) {
            return CHECK_SQUARE;
        }
        if (square.equals(selected)) {
            return SELECTED_SQUARE;
        }
        return baseColorOf(square);
    }

    public void clearSelection() {
        selected = null;
    }

    private void buildSquares() {
        Rank[] ranks = Rank.values();
        File[] files = File.values();
        for (int row = ranks.length - 1; row >= 0; row--) {
            for (File file : files) {
                Square square = Square.of(file, ranks[row]);
                JButton button = createSquareButton(square);
                buttons.put(square, button);
                add(button);
            }
        }
    }

    private JButton createSquareButton(Square square) {
        JButton button = new JButton();
        button.setFont(new Font("Serif", Font.PLAIN, 36));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setBackground(baseColorOf(square));
        if (interactive) {
            button.addActionListener(e -> handleSquareClick(square));
        }
        return button;
    }

    private void handleSquareClick(Square clicked) {
        if (!playable) {
            return;
        }
        if (selected == null) {
            selected = clicked;
            buttons.get(clicked).setBackground(SELECTED_SQUARE);
            return;
        }
        Square origin = selected;
        selected = null;
        buttons.get(origin).setBackground(baseColorOf(origin));
        if (!origin.equals(clicked)) {
            onMoveSelected.accept(origin, clicked);
        }
    }

    private java.awt.Color baseColorOf(Square square) {
        boolean isLight = (square.file().ordinal() + square.rank().ordinal()) % 2 != 0;
        return isLight ? LIGHT_SQUARE : DARK_SQUARE;
    }

    private String glyphOf(Piece piece) {
        return switch (piece.color()) {
            case WHITE -> switch (piece.type()) {
                case KING -> "\u2654";
                case QUEEN -> "\u2655";
                case ROOK -> "\u2656";
                case BISHOP -> "\u2657";
                case KNIGHT -> "\u2658";
                case PAWN -> "\u2659";
            };
            case BLACK -> switch (piece.type()) {
                case KING -> "\u265A";
                case QUEEN -> "\u265B";
                case ROOK -> "\u265C";
                case BISHOP -> "\u265D";
                case KNIGHT -> "\u265E";
                case PAWN -> "\u265F";
            };
        };
    }
}