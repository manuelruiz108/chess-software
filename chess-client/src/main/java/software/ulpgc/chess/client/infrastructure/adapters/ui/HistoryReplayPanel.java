package software.ulpgc.chess.client.infrastructure.adapters.ui;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.client.architecture.usecases.ReplayHistoryUseCase;
import software.ulpgc.chess.client.architecture.usecases.SyncGameUseCase;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

public final class HistoryReplayPanel extends JPanel {
    private static final Color BG_DARK = new Color(26, 31, 44);
    private static final Color CARD_BG = new Color(38, 45, 64);
    private static final Color INPUT_BG = new Color(52, 61, 86);
    private static final Color BORDER_COLOR = new Color(71, 84, 115);
    private static final Color TEXT_PRIMARY = new Color(241, 245, 249);
    private static final Color TEXT_MUTED = new Color(203, 213, 225);
    private static final Color BTN_BLUE = new Color(59, 130, 246);
    private static final Color BTN_EMERALD = new Color(16, 185, 129);
    private static final Color BTN_SLATE = new Color(71, 85, 105);

    private final SyncGameUseCase syncGame;
    private final ChessBoardPanel boardPanel;
    private final JComboBox<GameItem> gamesCombo;
    private final JLabel stepLabel;
    private ReplayHistoryUseCase replay;

    public HistoryReplayPanel(SyncGameUseCase syncGame) {
        this.syncGame = syncGame;
        this.boardPanel = new ChessBoardPanel((from, to) -> {}, false);
        this.gamesCombo = new JComboBox<>();
        this.stepLabel = new JLabel("Selecciona una partida guardada");
        setLayout(new BorderLayout(12, 12));
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(buildTopBar(), BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);
        add(buildControls(), BorderLayout.SOUTH);
    }

    private JPanel buildTopBar() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JLabel title = new JLabel("Partidas:");
        title.setForeground(TEXT_MUTED);
        title.setFont(new Font("SansSerif", Font.BOLD, 13));

        gamesCombo.setPreferredSize(new Dimension(360, 32));
        gamesCombo.setBackground(INPUT_BG);
        gamesCombo.setForeground(TEXT_PRIMARY);
        gamesCombo.setFont(new Font("SansSerif", Font.BOLD, 12));
        gamesCombo.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true));

        JButton loadListButton = styleButton(new JButton("Cargar histórico"), BTN_BLUE);
        JButton openGameButton = styleButton(new JButton("Reproducir"), BTN_EMERALD);
        loadListButton.addActionListener(e -> reloadHistory());
        openGameButton.addActionListener(e -> loadSelectedGame());

        addTopBarItem(panel, title, 0, 0.0, false);
        addTopBarItem(panel, gamesCombo, 1, 1.0, true);
        addTopBarItem(panel, loadListButton, 2, 0.0, false);
        addTopBarItem(panel, openGameButton, 3, 0.0, false);
        return panel;
    }

    private void addTopBarItem(JPanel panel, JComponent component, int column, double weightX, boolean fillHorizontal) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = column;
        gbc.gridy = 0;
        gbc.weightx = weightX;
        gbc.insets = new Insets(0, column == 0 ? 0 : 10, 0, 0);
        gbc.fill = fillHorizontal ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        panel.add(component, gbc);
    }

    private JPanel buildControls() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JButton first = styleButton(new JButton("|<"), BTN_SLATE);
        JButton prev = styleButton(new JButton("<"), BTN_SLATE);
        JButton next = styleButton(new JButton(">"), BTN_SLATE);
        JButton last = styleButton(new JButton(">|"), BTN_SLATE);
        first.addActionListener(e -> applyStep(() -> replay.stepFirst()));
        prev.addActionListener(e -> applyStep(() -> replay.stepBackward()));
        next.addActionListener(e -> applyStep(() -> replay.stepForward()));
        last.addActionListener(e -> applyStep(() -> replay.stepLast()));

        stepLabel.setForeground(TEXT_PRIMARY);
        stepLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        stepLabel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        panel.add(first);
        panel.add(prev);
        panel.add(stepLabel);
        panel.add(next);
        panel.add(last);
        return panel;
    }

    private JButton styleButton(JButton button, Color bg) {
        button.setBackground(bg);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        return button;
    }

    private void reloadHistory() {
        try {
            List<Game> games = syncGame.history();
            gamesCombo.removeAllItems();
            games.forEach(game -> gamesCombo.addItem(new GameItem(game)));
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSelectedGame() {
        GameItem selected = (GameItem) gamesCombo.getSelectedItem();
        if (selected == null) return;
        replay = ReplayHistoryUseCase.of(selected.game());
        refreshReplayView();
    }

    private void applyStep(Runnable stepAction) {
        if (replay == null) return;
        stepAction.run();
        refreshReplayView();
        ChessSoundPlayer.playMove();
    }

    private void refreshReplayView() {
        boardPanel.render(replay.board());
        stepLabel.setText(replay.statusText());
    }

    private record GameItem(Game game) {
        @Override
        public String toString() {
            String detail = game.result() == Game.Result.DRAW
                    ? game.result() + " (" + game.drawReason() + ")"
                    : game.result().name();
            return game.id().substring(0, Math.min(8, game.id().length()))
                    + " [" + game.state() + " | " + detail + " - " + game.moves().size() + " jugadas]";
        }
    }
}