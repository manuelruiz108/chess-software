package software.ulpgc.chess.client.infrastructure.adapters.ui;

import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.Board;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Position;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.File;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;

public final class ChessBoardPanel extends JPanel {
    private static final java.awt.Color OUTER_BG = new java.awt.Color(26, 31, 44);
    private static final java.awt.Color FRAME_BG = new java.awt.Color(38, 45, 64);
    private static final java.awt.Color FRAME_BORDER = new java.awt.Color(71, 84, 115);
    private static final java.awt.Color COORD_COLOR = new java.awt.Color(251, 191, 36);
    private static final java.awt.Color LIGHT_SQUARE = new java.awt.Color(238, 238, 210);
    private static final java.awt.Color DARK_SQUARE = new java.awt.Color(118, 150, 86);
    private static final java.awt.Color LAST_MOVE_LIGHT = new java.awt.Color(205, 210, 106);
    private static final java.awt.Color LAST_MOVE_DARK = new java.awt.Color(170, 162, 58);
    private static final java.awt.Color SELECTED_SQUARE = new java.awt.Color(246, 246, 105);
    private static final java.awt.Color CHECK_SQUARE = new java.awt.Color(235, 64, 52);
    private static final java.awt.Color LEGAL_DOT_COLOR = new java.awt.Color(20, 83, 45, 115);
    private static final java.awt.Color LEGAL_CAPTURE_COLOR = new java.awt.Color(220, 38, 38, 175);

    private final Map<Square, SquareButton> buttons = new HashMap<>();
    private final List<JLabel> coordinateLabels = new ArrayList<>();
    private final JPanel boardContainer = new JPanel(new BorderLayout(4, 4));
    private final JPanel gridPanel = new JPanel(new GridLayout(8, 8));
    private final JPanel ranksBar = new JPanel(new GridLayout(8, 1));
    private final JPanel filesBar = new JPanel(new BorderLayout(4, 0));
    private final JPanel filesPanel = new JPanel(new GridLayout(1, 8));
    private final JLabel cornerLabel = new JLabel();
    private final BiConsumer<Square, Square> onMoveSelected;
    private final boolean interactive;
    private final MoveValidator validator = MoveValidator.defaultRules();

    private Color orientation = Color.WHITE;
    private Color localColor;
    private Position currentPosition = Position.initial();
    private Board lastBoard = Board.standard();
    private Move lastMove;
    private boolean lastInCheck;
    private Color lastTurn = Color.WHITE;
    private boolean playable;
    private Square selected;
    private Set<Square> legalTargets = Set.of();
    private int lastPieceFontSize = -1;

    public ChessBoardPanel(BiConsumer<Square, Square> onMoveSelected, boolean interactive) {
        this.onMoveSelected = onMoveSelected;
        this.interactive = interactive;
        this.playable = interactive;
        setLayout(null);
        setBackground(OUTER_BG);
        setPreferredSize(new Dimension(560, 560));
        setMinimumSize(new Dimension(360, 360));
        configureContainer();
        add(boardContainer);
        rebuildBoardLayout();
        render(Board.standard());
    }

    private void configureContainer() {
        boardContainer.setBackground(FRAME_BG);
        boardContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FRAME_BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        gridPanel.setBorder(BorderFactory.createLineBorder(FRAME_BORDER, 2));
        ranksBar.setOpaque(false);
        filesBar.setOpaque(false);
        filesPanel.setOpaque(false);
        filesBar.add(cornerLabel, BorderLayout.WEST);
        filesBar.add(filesPanel, BorderLayout.CENTER);

        boardContainer.add(ranksBar, BorderLayout.WEST);
        boardContainer.add(gridPanel, BorderLayout.CENTER);
        boardContainer.add(filesBar, BorderLayout.SOUTH);
    }

    public void setOrientation(Color side) {
        Color target = side == null ? Color.WHITE : side;
        if (this.orientation == target) {
            return;
        }
        this.orientation = target;
        clearSelectionState();
        this.lastPieceFontSize = -1;
        rebuildBoardLayout();
        repaintBoardState();
        revalidate();
        repaint();
    }

    public void setLocalColor(Color side) {
        this.localColor = side;
    }

    private void rebuildBoardLayout() {
        buttons.clear();
        coordinateLabels.clear();
        gridPanel.removeAll();
        ranksBar.removeAll();
        filesPanel.removeAll();

        Rank[] ranks = Rank.values();
        File[] files = File.values();
        boolean whiteBottom = orientation == Color.WHITE;

        for (int r = 0; r < 8; r++) {
            int rankIndex = whiteBottom ? (7 - r) : r;
            Rank rank = ranks[rankIndex];
            ranksBar.add(coordinateLabel(String.valueOf(rankIndex + 1)));
            for (int f = 0; f < 8; f++) {
                int fileIndex = whiteBottom ? f : (7 - f);
                Square square = Square.of(files[fileIndex], rank);
                SquareButton button = createSquareButton(square);
                buttons.put(square, button);
                gridPanel.add(button);
            }
        }

        for (int f = 0; f < 8; f++) {
            int fileIndex = whiteBottom ? f : (7 - f);
            filesPanel.add(coordinateLabel(files[fileIndex].name().toLowerCase()));
        }
    }

    @Override
    public void doLayout() {
        int availableWidth = getWidth() - 8;
        int availableHeight = getHeight() - 8;
        int side = Math.max(300, Math.min(availableWidth, availableHeight));
        int offsetX = Math.max(0, (getWidth() - side) / 2);
        int offsetY = Math.max(0, (getHeight() - side) / 2);

        int coordThickness = Math.max(22, side / 22);
        ranksBar.setPreferredSize(new Dimension(coordThickness, side - coordThickness));
        filesBar.setPreferredSize(new Dimension(side, coordThickness));
        cornerLabel.setPreferredSize(new Dimension(coordThickness, coordThickness));

        boardContainer.setBounds(offsetX, offsetY, side, side);
        boardContainer.doLayout();
        scaleFonts(side, coordThickness);
    }

    private void scaleFonts(int side, int coordThickness) {
        int cellSize = Math.max(24, (side - coordThickness - 24) / 8);
        int pieceFontSize = Math.max(20, (int) (cellSize * 0.72));
        if (pieceFontSize == lastPieceFontSize) {
            return;
        }
        lastPieceFontSize = pieceFontSize;
        Font pieceFont = new Font("Serif", Font.PLAIN, pieceFontSize);
        Font coordFont = new Font("SansSerif", Font.BOLD, Math.max(11, coordThickness / 2 + 2));
        buttons.values().forEach(button -> button.setFont(pieceFont));
        coordinateLabels.forEach(label -> label.setFont(coordFont));
    }

    public void setPlayable(boolean playable) {
        this.playable = interactive && playable;
        if (!this.playable) {
            clearSelection();
        }
    }

    public void render(Board board) {
        this.currentPosition = null;
        this.lastMove = null;
        render(board, false, Color.WHITE);
    }

    public void render(Board board, boolean inCheck, Color turn) {
        this.lastBoard = board;
        this.lastInCheck = inCheck;
        this.lastTurn = turn;
        clearSelectionState();
        repaintBoardState();
    }

    public void render(Position position, boolean inCheck, Move lastMove) {
        this.currentPosition = position;
        this.lastBoard = position.board();
        this.lastInCheck = inCheck;
        this.lastTurn = position.turn();
        this.lastMove = lastMove;
        clearSelectionState();
        repaintBoardState();
    }

    public void clearSelection() {
        clearSelectionState();
        repaintBoardState();
    }

    private void clearSelectionState() {
        selected = null;
        legalTargets = Set.of();
    }

    private void repaintBoardState() {
        Optional<Square> checkedKing = lastInCheck ? lastBoard.findKing(lastTurn) : Optional.empty();
        buttons.forEach((square, button) -> {
            Optional<Piece> piece = lastBoard.pieceAt(square);
            button.setText(piece.map(this::glyphOf).orElse(""));
            button.setBackground(resolveBackground(square, checkedKing));
            button.setLegalIndicator(legalTargets.contains(square), piece.isPresent());
        });
    }

    private JLabel coordinateLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(COORD_COLOR);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        coordinateLabels.add(label);
        return label;
    }

    private java.awt.Color resolveBackground(Square square, Optional<Square> checkedKing) {
        if (checkedKing.map(square::equals).orElse(false)) {
            return CHECK_SQUARE;
        }
        if (square.equals(selected)) {
            return SELECTED_SQUARE;
        }
        if (isLastMoveSquare(square)) {
            return isLightSquare(square) ? LAST_MOVE_LIGHT : LAST_MOVE_DARK;
        }
        return baseColorOf(square);
    }

    private boolean isLastMoveSquare(Square square) {
        return lastMove != null && (square.equals(lastMove.from()) || square.equals(lastMove.to()));
    }

    private SquareButton createSquareButton(Square square) {
        SquareButton button = new SquareButton();
        button.setFont(new Font("Serif", Font.PLAIN, 38));
        button.setForeground(new java.awt.Color(20, 20, 20));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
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
            selectSquareIfAllowed(clicked);
            return;
        }
        if (selected.equals(clicked)) {
            clearSelection();
            return;
        }
        if (canSelectPieceAt(clicked) && !legalTargets.contains(clicked)) {
            selectSquareIfAllowed(clicked);
            return;
        }
        Square origin = selected;
        clearSelection();
        onMoveSelected.accept(origin, clicked);
    }

    private void selectSquareIfAllowed(Square square) {
        if (currentPosition != null && !canSelectPieceAt(square)) {
            return;
        }
        selected = square;
        legalTargets = computeLegalTargets(square);
        repaintBoardState();
    }

    private boolean canSelectPieceAt(Square square) {
        if (currentPosition == null) {
            return lastBoard.pieceAt(square).isPresent();
        }
        Optional<Piece> pieceOpt = currentPosition.pieceAt(square);
        if (pieceOpt.isEmpty()) {
            return false;
        }
        Color pieceColor = pieceOpt.get().color();
        if (pieceColor != currentPosition.turn()) {
            return false;
        }
        return localColor == null || pieceColor == localColor;
    }

    private Set<Square> computeLegalTargets(Square origin) {
        if (currentPosition == null) {
            return Set.of();
        }
        Optional<Piece> pieceOpt = currentPosition.pieceAt(origin);
        if (pieceOpt.isEmpty() || pieceOpt.get().color() != currentPosition.turn()) {
            return Set.of();
        }
        Piece piece = pieceOpt.get();
        Rank promotionRank = piece.color() == Color.WHITE ? Rank.R8 : Rank.R1;
        Set<Square> targets = new HashSet<>();

        for (File file : File.values()) {
            for (Rank rank : Rank.values()) {
                Square target = Square.of(file, rank);
                if (origin.equals(target)) {
                    continue;
                }
                String promotion = (piece.hasType(Piece.Type.PAWN) && rank == promotionRank)
                        ? Piece.Type.QUEEN.name()
                        : null;
                Move candidate = Move.parse(origin.notation(), target.notation(), promotion);
                if (validator.isValid(currentPosition, candidate)) {
                    targets.add(target);
                }
            }
        }
        return Set.copyOf(targets);
    }

    private boolean isLightSquare(Square square) {
        return (square.file().ordinal() + square.rank().ordinal()) % 2 != 0;
    }

    private java.awt.Color baseColorOf(Square square) {
        return isLightSquare(square) ? LIGHT_SQUARE : DARK_SQUARE;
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

    private static final class SquareButton extends JButton {
        private boolean legalTarget;
        private boolean occupied;

        void setLegalIndicator(boolean legalTarget, boolean occupied) {
            if (this.legalTarget != legalTarget || this.occupied != occupied) {
                this.legalTarget = legalTarget;
                this.occupied = occupied;
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (!legalTarget) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int minDim = Math.min(w, h);
            if (occupied) {
                g2.setColor(LEGAL_CAPTURE_COLOR);
                float strokeWidth = Math.max(3f, minDim * 0.08f);
                g2.setStroke(new BasicStroke(strokeWidth));
                int inset = (int) (strokeWidth / 2f) + 2;
                g2.drawOval(inset, inset, w - inset * 2, h - inset * 2);
            } else {
                g2.setColor(LEGAL_DOT_COLOR);
                int diameter = Math.max(12, (int) (minDim * 0.30));
                g2.fillOval((w - diameter) / 2, (h - diameter) / 2, diameter, diameter);
            }
            g2.dispose();
        }
    }
}