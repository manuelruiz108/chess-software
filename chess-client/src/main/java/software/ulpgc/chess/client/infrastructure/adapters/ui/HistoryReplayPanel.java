package software.ulpgc.chess.client.infrastructure.adapters.ui;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.client.architecture.usecases.ReplayHistoryUseCase;
import software.ulpgc.chess.client.architecture.usecases.SyncGameUseCase;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public final class HistoryReplayPanel extends JPanel {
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
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(buildTopBar(), BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);
        add(buildControls(), BorderLayout.SOUTH);
    }

    private JPanel buildTopBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton loadListButton = new JButton("Cargar histórico");
        JButton openGameButton = new JButton("Reproducir");
        loadListButton.addActionListener(e -> reloadHistory());
        openGameButton.addActionListener(e -> loadSelectedGame());
        panel.add(new JLabel("Partidas:"));
        panel.add(gamesCombo);
        panel.add(loadListButton);
        panel.add(openGameButton);
        return panel;
    }

    private JPanel buildControls() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton first = new JButton("|<");
        JButton prev = new JButton("<");
        JButton next = new JButton(">");
        JButton last = new JButton(">|");
        first.addActionListener(e -> applyStep(() -> replay.stepFirst()));
        prev.addActionListener(e -> applyStep(() -> replay.stepBackward()));
        next.addActionListener(e -> applyStep(() -> replay.stepForward()));
        last.addActionListener(e -> applyStep(() -> replay.stepLast()));
        panel.add(first);
        panel.add(prev);
        panel.add(stepLabel);
        panel.add(next);
        panel.add(last);
        return panel;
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