package software.ulpgc.chess.client.infrastructure.adapters.ui;

import software.ulpgc.chess.architecture.model.ChatMessage;
import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.model.Move;
import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.model.State;
import software.ulpgc.chess.architecture.model.TimeControl;
import software.ulpgc.chess.architecture.model.board.Color;
import software.ulpgc.chess.architecture.model.board.Piece;
import software.ulpgc.chess.architecture.model.board.Rank;
import software.ulpgc.chess.architecture.model.board.Square;
import software.ulpgc.chess.client.architecture.ai.AiDifficulty;
import software.ulpgc.chess.client.architecture.ai.ChessAiEngine;
import software.ulpgc.chess.client.architecture.ports.ChessServicePort;
import software.ulpgc.chess.client.architecture.usecases.CheckTimeoutUseCase;
import software.ulpgc.chess.client.architecture.usecases.CreateRoomUseCase;
import software.ulpgc.chess.client.architecture.usecases.JoinRoomUseCase;
import software.ulpgc.chess.client.architecture.usecases.ListRoomsUseCase;
import software.ulpgc.chess.client.architecture.usecases.MakeMoveUseCase;
import software.ulpgc.chess.client.architecture.usecases.OfferDrawUseCase;
import software.ulpgc.chess.client.architecture.usecases.RematchUseCase;
import software.ulpgc.chess.client.architecture.usecases.ResignUseCase;
import software.ulpgc.chess.client.architecture.usecases.SendChatUseCase;
import software.ulpgc.chess.client.architecture.usecases.SyncGameUseCase;
import software.ulpgc.chess.client.infrastructure.adapters.FakeChessServiceAdapter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.TitledBorder;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class LobbyFrame extends JFrame {
    private static final java.awt.Color BG_DARK = new java.awt.Color(26, 31, 44);
    private static final java.awt.Color CARD_BG = new java.awt.Color(38, 45, 64);
    private static final java.awt.Color INPUT_BG = new java.awt.Color(52, 61, 86);
    private static final java.awt.Color CLOCK_ACTIVE_BG = new java.awt.Color(20, 83, 45);
    private static final java.awt.Color CLOCK_LOW_BG = new java.awt.Color(127, 29, 29);
    private static final java.awt.Color BORDER_COLOR = new java.awt.Color(71, 84, 115);
    private static final java.awt.Color TEXT_PRIMARY = new java.awt.Color(241, 245, 249);
    private static final java.awt.Color TEXT_MUTED = new java.awt.Color(203, 213, 225);
    private static final java.awt.Color BTN_EMERALD = new java.awt.Color(16, 185, 129);
    private static final java.awt.Color BTN_BLUE = new java.awt.Color(59, 130, 246);
    private static final java.awt.Color BTN_AMBER = new java.awt.Color(217, 119, 6);
    private static final java.awt.Color BTN_CRIMSON = new java.awt.Color(220, 38, 38);
    private static final java.awt.Color BTN_VIOLET = new java.awt.Color(124, 58, 237);
    private static final java.awt.Color BTN_TEAL = new java.awt.Color(13, 148, 136);
    private static final java.awt.Color BTN_SLATE = new java.awt.Color(71, 85, 105);
    private static final java.awt.Color ALERT_CHECK = new java.awt.Color(255, 107, 107);
    private static final java.awt.Color ALERT_GOLD = new java.awt.Color(251, 191, 36);
    private static final java.awt.Color ALERT_SUCCESS = new java.awt.Color(52, 211, 153);

    private record RoomSnapshot(Room room, Game game) {
    }

    private final CreateRoomUseCase onlineCreateRoom;
    private final JoinRoomUseCase onlineJoinRoom;
    private final ListRoomsUseCase onlineListRooms;
    private final MakeMoveUseCase onlineMakeMove;
    private final OfferDrawUseCase onlineOfferDraw;
    private final ResignUseCase onlineResignGame;
    private final RematchUseCase onlineRequestRematch;
    private final CheckTimeoutUseCase onlineCheckTimeout;
    private final SendChatUseCase onlineSendChat;
    private final SyncGameUseCase onlineSyncGame;

    private CreateRoomUseCase createRoom;
    private JoinRoomUseCase joinRoom;
    private ListRoomsUseCase listRooms;
    private MakeMoveUseCase makeMove;
    private OfferDrawUseCase offerDraw;
    private ResignUseCase resignGame;
    private RematchUseCase requestRematch;
    private CheckTimeoutUseCase checkTimeout;
    private SendChatUseCase sendChat;
    private SyncGameUseCase syncGame;

    private final ChessAiEngine aiEngine = new ChessAiEngine();
    private final AtomicBoolean aiMoveInFlight = new AtomicBoolean(false);
    private boolean vsAiMode;
    private String aiPlayerName;
    private AiDifficulty activeAiDifficulty = AiDifficulty.MEDIUM;

    private final JTextField playerField = new JTextField(10);
    private final JComboBox<TimeControl> timeControlCombo = new JComboBox<>(TimeControl.values());
    private final JTextField codeField = new JTextField(7);
    private final JComboBox<String> openRoomsCombo = new JComboBox<>();
    private final JComboBox<AiDifficulty> aiDifficultyCombo = new JComboBox<>(AiDifficulty.values());
    private final JButton drawButton = new JButton("Ofrecer Tablas");
    private final JButton resignButton = new JButton("Rendirse");
    private final JButton rematchButton = new JButton("Revancha");
    private final JLabel statusLabel = new JLabel("Crea una sala, únete con un código o juega contra la IA");
    private final JTextArea movesArea = new JTextArea();

    private final JTextArea chatArea = new JTextArea();
    private final JTextField chatInputField = new JTextField();
    private final JButton sendChatButton = new JButton("Enviar");

    private final JPanel topClockCard = new JPanel(new BorderLayout(4, 2));
    private final JLabel topClockTitle = new JLabel("Rival (NEGRAS)");
    private final JLabel topClockValue = new JLabel("05:00", SwingConstants.RIGHT);
    private final JLabel topMaterialLabel = new JLabel("Sin capturas");

    private final JPanel bottomClockCard = new JPanel(new BorderLayout(4, 2));
    private final JLabel bottomClockTitle = new JLabel("Tú (BLANCAS)");
    private final JLabel bottomClockValue = new JLabel("05:00", SwingConstants.RIGHT);
    private final JLabel bottomMaterialLabel = new JLabel("Sin capturas");

    private final ChessBoardPanel boardPanel;
    private final AtomicBoolean timeoutRequestInFlight = new AtomicBoolean(false);

    private Room activeRoom;
    private Game currentGame;
    private String localPlayer;
    private boolean gameOverAnnounced;

    public LobbyFrame(
            CreateRoomUseCase createRoom,
            JoinRoomUseCase joinRoom,
            ListRoomsUseCase listRooms,
            MakeMoveUseCase makeMove,
            OfferDrawUseCase offerDraw,
            ResignUseCase resignGame,
            RematchUseCase requestRematch,
            CheckTimeoutUseCase checkTimeout,
            SendChatUseCase sendChat,
            SyncGameUseCase syncGame) {
        this.onlineCreateRoom = createRoom;
        this.onlineJoinRoom = joinRoom;
        this.onlineListRooms = listRooms;
        this.onlineMakeMove = makeMove;
        this.onlineOfferDraw = offerDraw;
        this.onlineResignGame = resignGame;
        this.onlineRequestRematch = requestRematch;
        this.onlineCheckTimeout = checkTimeout;
        this.onlineSendChat = sendChat;
        this.onlineSyncGame = syncGame;
        activateOnlineGateway();
        this.boardPanel = new ChessBoardPanel(this::onMoveAttempt, true);
        timeControlCombo.setSelectedItem(TimeControl.FIVE_MINUTES);
        aiDifficultyCombo.setSelectedItem(AiDifficulty.MEDIUM);
        configureWindow();
        startClockTicker();
    }

    private void activateOnlineGateway() {
        this.vsAiMode = false;
        this.aiPlayerName = null;
        this.aiMoveInFlight.set(false);
        this.createRoom = onlineCreateRoom;
        this.joinRoom = onlineJoinRoom;
        this.listRooms = onlineListRooms;
        this.makeMove = onlineMakeMove;
        this.offerDraw = onlineOfferDraw;
        this.resignGame = onlineResignGame;
        this.requestRematch = onlineRequestRematch;
        this.checkTimeout = onlineCheckTimeout;
        this.sendChat = onlineSendChat;
        this.syncGame = onlineSyncGame;
    }

    private void activateLocalAiGateway(AiDifficulty difficulty) {
        ChessServicePort localAiService = new FakeChessServiceAdapter();
        this.vsAiMode = true;
        this.activeAiDifficulty = difficulty;
        this.aiPlayerName = difficulty.label();
        this.aiMoveInFlight.set(false);
        this.createRoom = new CreateRoomUseCase(localAiService);
        this.joinRoom = new JoinRoomUseCase(localAiService);
        this.listRooms = new ListRoomsUseCase(localAiService);
        this.makeMove = new MakeMoveUseCase(localAiService);
        this.offerDraw = new OfferDrawUseCase(localAiService);
        this.resignGame = new ResignUseCase(localAiService);
        this.requestRematch = new RematchUseCase(localAiService);
        this.checkTimeout = new CheckTimeoutUseCase(localAiService);
        this.sendChat = new SendChatUseCase(localAiService);
        this.syncGame = new SyncGameUseCase(localAiService);
    }

    private void configureWindow() {
        setTitle("Chess Software - ULPGC");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1040, 750));
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.setBackground(CARD_BG);
        tabs.setForeground(TEXT_PRIMARY);
        tabs.addTab("Partida en Sala", buildGameTab());
        tabs.addTab("Histórico y Replay", new HistoryReplayPanel(onlineSyncGame));
        setContentPane(tabs);
        pack();
        setLocationRelativeTo(null);
    }

    private void startClockTicker() {
        Timer ticker = new Timer(100, e -> updateClocksDisplay());
        ticker.start();
    }

    private JPanel buildGameTab() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(buildSessionControls(), BorderLayout.NORTH);
        root.add(boardPanel, BorderLayout.CENTER);
        root.add(buildRightSidebar(), BorderLayout.EAST);
        root.add(buildStatusBanner(), BorderLayout.SOUTH);
        return root;
    }

    private JPanel buildSessionControls() {
        JPanel wrapper = new JPanel(new GridLayout(2, 1, 6, 8));
        wrapper.setBackground(CARD_BG);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        wrapper.add(buildTopControlRow());
        wrapper.add(buildBottomControlRow());
        return wrapper;
    }

    private JPanel buildTopControlRow() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);

        JButton createButton = styleButton(new JButton("Crear Sala"), BTN_EMERALD);
        JButton joinButton = styleButton(new JButton("Unirse"), BTN_BLUE);
        styleButton(drawButton, BTN_SLATE);
        styleButton(resignButton, BTN_SLATE);
        styleButton(rematchButton, BTN_SLATE);
        createButton.addActionListener(e -> handleCreateRoom());
        joinButton.addActionListener(e -> handleJoinRoom(codeField.getText()));
        drawButton.setEnabled(false);
        drawButton.addActionListener(e -> handleOfferDraw());
        resignButton.setEnabled(false);
        resignButton.addActionListener(e -> handleResign());
        rematchButton.setEnabled(false);
        rematchButton.addActionListener(e -> handleRematch());

        styleTextField(playerField);
        styleTextField(codeField);
        styleGenericCombo(timeControlCombo, 140);

        addGridItem(row, styledLabel("Jugador:"), 0, 0.0, false);
        addGridItem(row, playerField, 1, 0.45, true);
        addGridItem(row, styledLabel("Ritmo:"), 2, 0.0, false);
        addGridItem(row, timeControlCombo, 3, 0.0, false);
        addGridItem(row, createButton, 4, 0.0, false);
        addGridItem(row, styledLabel("Código:"), 5, 0.0, false);
        addGridItem(row, codeField, 6, 0.35, true);
        addGridItem(row, joinButton, 7, 0.0, false);
        addGridItem(row, drawButton, 8, 0.0, false);
        addGridItem(row, resignButton, 9, 0.0, false);
        addGridItem(row, rematchButton, 10, 0.0, false);
        return row;
    }

    private JPanel buildBottomControlRow() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);

        JButton refreshButton = styleButton(new JButton("Listar Abiertas"), BTN_SLATE);
        JButton joinListedButton = styleButton(new JButton("Entrar en Seleccionada"), BTN_BLUE);
        JButton playAiButton = styleButton(new JButton("Jugar vs IA"), BTN_TEAL);

        refreshButton.addActionListener(e -> handleRefreshRooms());
        joinListedButton.addActionListener(e -> handleJoinSelected());
        playAiButton.addActionListener(e -> handleStartVsAi());
        styleComboBox(openRoomsCombo, 240, "ABC123 (Jugador Blanca)");
        styleGenericCombo(aiDifficultyCombo, 115);

        addGridItem(row, styledLabel("Salas:"), 0, 0.0, false);
        addGridItem(row, openRoomsCombo, 1, 1.0, true);
        addGridItem(row, refreshButton, 2, 0.0, false);
        addGridItem(row, joinListedButton, 3, 0.0, false);
        addGridItem(row, styledLabel("Modo Solitario:"), 4, 0.0, false);
        addGridItem(row, aiDifficultyCombo, 5, 0.0, false);
        addGridItem(row, playAiButton, 6, 0.0, false);
        return row;
    }

    private void addGridItem(JPanel panel, JComponent component, int column, double weightX, boolean fillHorizontal) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = column;
        gbc.gridy = 0;
        gbc.weightx = weightX;
        gbc.insets = new Insets(0, column == 0 ? 0 : 7, 0, 0);
        gbc.fill = fillHorizontal ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(component, gbc);
    }

    private JPanel buildRightSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(8, 8));
        sidebar.setBackground(BG_DARK);
        sidebar.setPreferredSize(new Dimension(285, 580));
        sidebar.setMinimumSize(new Dimension(260, 400));

        configureClockCard(topClockCard, topClockTitle, topClockValue, topMaterialLabel);
        configureClockCard(bottomClockCard, bottomClockTitle, bottomClockValue, bottomMaterialLabel);

        JPanel centerStack = new JPanel(new GridLayout(2, 1, 0, 8));
        centerStack.setOpaque(false);
        centerStack.add(buildMovesScroll());
        centerStack.add(buildChatPanel());

        sidebar.add(topClockCard, BorderLayout.NORTH);
        sidebar.add(centerStack, BorderLayout.CENTER);
        sidebar.add(bottomClockCard, BorderLayout.SOUTH);
        return sidebar;
    }

    private void configureClockCard(JPanel card, JLabel title, JLabel value, JLabel materialLabel) {
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        title.setForeground(TEXT_MUTED);
        title.setFont(new Font("SansSerif", Font.BOLD, 12));
        value.setForeground(TEXT_PRIMARY);
        value.setFont(new Font("Monospaced", Font.BOLD, 24));
        materialLabel.setForeground(ALERT_GOLD);
        materialLabel.setFont(new Font("Serif", Font.PLAIN, 15));
        card.add(title, BorderLayout.WEST);
        card.add(value, BorderLayout.EAST);
        card.add(materialLabel, BorderLayout.SOUTH);
    }

    private JScrollPane buildMovesScroll() {
        movesArea.setEditable(false);
        movesArea.setBackground(CARD_BG);
        movesArea.setForeground(TEXT_PRIMARY);
        movesArea.setFont(new Font("Monospaced", Font.BOLD, 13));
        movesArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        JScrollPane scroll = new JScrollPane(movesArea);
        scroll.getViewport().setBackground(CARD_BG);
        scroll.setBorder(titledCardBorder("Movimientos", ALERT_GOLD));
        scroll.setBackground(BG_DARK);
        return scroll;
    }

    private JPanel buildChatPanel() {
        JPanel panel = new JPanel(new BorderLayout(4, 6));
        panel.setBackground(CARD_BG);
        panel.setBorder(titledCardBorder("Chat de Partida", ALERT_SUCCESS));

        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setBackground(CARD_BG);
        chatArea.setForeground(TEXT_PRIMARY);
        chatArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
        chatArea.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        JScrollPane chatScroll = new JScrollPane(chatArea);
        chatScroll.setBorder(BorderFactory.createEmptyBorder());
        chatScroll.getViewport().setBackground(CARD_BG);

        JPanel inputRow = new JPanel(new BorderLayout(6, 0));
        inputRow.setOpaque(false);
        inputRow.setBorder(BorderFactory.createEmptyBorder(0, 6, 6, 6));

        styleTextField(chatInputField);
        chatInputField.setEnabled(false);
        chatInputField.addActionListener(e -> handleSendChat());

        styleButton(sendChatButton, BTN_BLUE);
        sendChatButton.setEnabled(false);
        sendChatButton.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        sendChatButton.addActionListener(e -> handleSendChat());

        inputRow.add(chatInputField, BorderLayout.CENTER);
        inputRow.add(sendChatButton, BorderLayout.EAST);

        panel.add(chatScroll, BorderLayout.CENTER);
        panel.add(inputRow, BorderLayout.SOUTH);
        return panel;
    }

    private TitledBorder titledCardBorder(String title, java.awt.Color titleColor) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                title
        );
        border.setTitleColor(titleColor);
        border.setTitleFont(new Font("SansSerif", Font.BOLD, 13));
        return border;
    }

    private JPanel buildStatusBanner() {
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(CARD_BG);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        statusLabel.setForeground(TEXT_PRIMARY);
        banner.add(statusLabel, BorderLayout.CENTER);
        return banner;
    }

    private JLabel styledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_MUTED);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        return label;
    }

    private void styleTextField(JTextField field) {
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setFont(new Font("SansSerif", Font.BOLD, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
    }

    private void styleGenericCombo(JComboBox<?> combo, int width) {
        combo.setPreferredSize(new Dimension(width, 32));
        combo.setBackground(INPUT_BG);
        combo.setForeground(TEXT_PRIMARY);
        combo.setFont(new Font("SansSerif", Font.BOLD, 12));
        combo.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true));
    }

    private void styleComboBox(JComboBox<String> combo, int width, String prototype) {
        combo.setPreferredSize(new Dimension(width, 32));
        combo.setPrototypeDisplayValue(prototype);
        combo.setBackground(INPUT_BG);
        combo.setForeground(TEXT_PRIMARY);
        combo.setFont(new Font("SansSerif", Font.BOLD, 12));
        combo.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true));
    }

    private JButton styleButton(JButton button, java.awt.Color bg) {
        button.setBackground(bg);
        button.setForeground(java.awt.Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(7, 11, 7, 11));
        return button;
    }

    private void handleCreateRoom() {
        try {
            activateOnlineGateway();
            localPlayer = playerField.getText().trim();
            TimeControl selectedControl = (TimeControl) timeControlCombo.getSelectedItem();
            activeRoom = createRoom.execute(localPlayer, selectedControl);
            currentGame = null;
            gameOverAnnounced = false;
            timeoutRequestInFlight.set(false);
            topMaterialLabel.setText("Sin capturas");
            bottomMaterialLabel.setText("Sin capturas");
            codeField.setText(activeRoom.code());
            boardPanel.setOrientation(Color.WHITE);
            boardPanel.setLocalColor(Color.WHITE);
            enableChatControls(true);
            subscribeToRoom(activeRoom.code());
            refreshGameState();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void handleJoinRoom(String code) {
        try {
            activateOnlineGateway();
            localPlayer = playerField.getText().trim();
            activeRoom = joinRoom.execute(code, localPlayer);
            currentGame = null;
            gameOverAnnounced = false;
            timeoutRequestInFlight.set(false);
            topMaterialLabel.setText("Sin capturas");
            bottomMaterialLabel.setText("Sin capturas");
            codeField.setText(activeRoom.code());
            Color side = activeRoom.whitePlayer().equals(localPlayer) ? Color.WHITE : Color.BLACK;
            boardPanel.setOrientation(side);
            boardPanel.setLocalColor(side);
            enableChatControls(true);
            subscribeToRoom(activeRoom.code());
            refreshGameState();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void handleStartVsAi() {
        try {
            AiDifficulty difficulty = (AiDifficulty) aiDifficultyCombo.getSelectedItem();
            AiDifficulty chosen = difficulty != null ? difficulty : AiDifficulty.MEDIUM;
            activateLocalAiGateway(chosen);

            String typedName = playerField.getText().trim();
            localPlayer = typedName.isEmpty() ? "Jugador" : typedName;
            if (typedName.isEmpty()) {
                playerField.setText(localPlayer);
            }
            if (localPlayer.equals(aiPlayerName)) {
                localPlayer = localPlayer + " (Tú)";
            }

            TimeControl selectedControl = (TimeControl) timeControlCombo.getSelectedItem();
            Room created = createRoom.execute(localPlayer, selectedControl);
            activeRoom = joinRoom.execute(created.code(), aiPlayerName);
            currentGame = null;
            gameOverAnnounced = false;
            timeoutRequestInFlight.set(false);
            topMaterialLabel.setText("Sin capturas");
            bottomMaterialLabel.setText("Sin capturas");
            codeField.setText(activeRoom.code());
            boardPanel.setOrientation(Color.WHITE);
            boardPanel.setLocalColor(Color.WHITE);
            enableChatControls(true);
            sendChat.execute(activeRoom.code(), aiPlayerName, "¡Hola " + localPlayer + "! Jugamos en nivel " + chosen.label() + ".");
            refreshGameState();
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void enableChatControls(boolean enabled) {
        chatInputField.setEnabled(enabled);
        sendChatButton.setEnabled(enabled);
    }

    private void handleSendChat() {
        if (activeRoom == null) {
            return;
        }
        String text = chatInputField.getText().trim();
        if (text.isEmpty()) {
            return;
        }
        chatInputField.setText("");
        CompletableFuture.supplyAsync(() -> {
            Game updated = sendChat.execute(activeRoom.code(), localPlayer, text);
            if (vsAiMode && aiPlayerName != null) {
                updated = sendChat.execute(activeRoom.code(), aiPlayerName, "¡Buena jugada, sigamos!");
            }
            return updated;
        }).whenComplete((updated, error) -> SwingUtilities.invokeLater(() -> {
            if (error != null) {
                Throwable cause = error.getCause() != null ? error.getCause() : error;
                showError(cause.getMessage());
            } else if (updated != null) {
                renderGame(updated);
            }
        }));
    }

    private void handleOfferDraw() {
        if (activeRoom == null) {
            return;
        }
        try {
            Game updated = offerDraw.execute(activeRoom.code(), localPlayer);
            if (vsAiMode && aiPlayerName != null && updated.state() == State.IN_PROGRESS) {
                int eval = aiEngine.evaluatePosition(updated.position());
                Color aiColor = activeRoom.whitePlayer().equals(aiPlayerName) ? Color.WHITE : Color.BLACK;
                int aiAdvantage = aiColor == Color.WHITE ? eval : -eval;
                if (aiAdvantage <= -200) {
                    updated = offerDraw.execute(activeRoom.code(), aiPlayerName);
                } else {
                    updated = sendChat.execute(activeRoom.code(), aiPlayerName, "De momento prefiero seguir jugando.");
                }
            }
            renderGame(updated);
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void handleResign() {
        if (activeRoom == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Seguro que deseas rendirte y dar la victoria al rival?",
                "Confirmar rendición",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            renderGame(resignGame.execute(activeRoom.code(), localPlayer));
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void handleRematch() {
        if (activeRoom == null) {
            return;
        }
        String code = activeRoom.code();
        CompletableFuture.supplyAsync(() -> {
            requestRematch.execute(code, localPlayer);
            if (vsAiMode && aiPlayerName != null) {
                requestRematch.execute(code, aiPlayerName);
            }
            Room latestRoom = syncGame.room(code);
            Game latestGame = syncGame.current(latestRoom.gameId());
            return new RoomSnapshot(latestRoom, latestGame);
        }).whenComplete((snapshot, error) -> SwingUtilities.invokeLater(() -> {
            if (error != null) {
                Throwable cause = error.getCause() != null ? error.getCause() : error;
                showError(cause.getMessage());
                return;
            }
            applyRoomSnapshot(snapshot);
        }));
    }

    private void handleRefreshRooms() {
        try {
            List<Room> rooms = onlineListRooms.execute();
            openRoomsCombo.removeAllItems();
            rooms.forEach(room -> openRoomsCombo.addItem(room.code() + " (" + room.whitePlayer() + ")"));
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void handleJoinSelected() {
        String item = (String) openRoomsCombo.getSelectedItem();
        if (item == null) {
            return;
        }
        handleJoinRoom(item.split(" ")[0]);
    }

    private void onMoveAttempt(Square from, Square to) {
        if (activeRoom == null) {
            showError("Primero debes crear o unirte a una sala");
            return;
        }
        try {
            Piece.Type promotion = null;
            if (isPromotionMove(from, to)) {
                Optional<Piece.Type> chosen = askPromotionPiece();
                if (chosen.isEmpty()) {
                    boardPanel.clearSelection();
                    return;
                }
                promotion = chosen.get();
            }
            Game updated = makeMove.execute(activeRoom.code(), localPlayer, from, to, promotion);
            renderGame(updated);
        } catch (RuntimeException e) {
            boardPanel.clearSelection();
            showError(e.getMessage());
        }
    }

    private boolean isPromotionMove(Square from, Square to) {
        if (currentGame == null) {
            return false;
        }
        return currentGame.position().pieceAt(from)
                .filter(piece -> piece.hasType(Piece.Type.PAWN))
                .map(piece -> to.rank() == (piece.color() == Color.WHITE ? Rank.R8 : Rank.R1))
                .orElse(false);
    }

    private Optional<Piece.Type> askPromotionPiece() {
        String[] options = {"Dama (Q)", "Torre (R)", "Alfil (B)", "Caballo (N)"};
        Piece.Type[] types = {Piece.Type.QUEEN, Piece.Type.ROOK, Piece.Type.BISHOP, Piece.Type.KNIGHT};
        int choice = JOptionPane.showOptionDialog(
                this,
                "Elige pieza para coronar el peón:",
                "Promoción de peón",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );
        return choice >= 0 && choice < types.length ? Optional.of(types[choice]) : Optional.empty();
    }

    private void subscribeToRoom(String roomCode) {
        syncGame.subscribe(roomCode, this::refreshGameState);
    }

    private void refreshGameState() {
        Room room = activeRoom;
        if (room == null) {
            return;
        }
        String code = room.code();
        CompletableFuture.supplyAsync(() -> {
            Room latestRoom = syncGame.room(code);
            Game latestGame = syncGame.current(latestRoom.gameId());
            return new RoomSnapshot(latestRoom, latestGame);
        }).thenAccept(snapshot -> SwingUtilities.invokeLater(() -> applyRoomSnapshot(snapshot)));
    }

    private void applyRoomSnapshot(RoomSnapshot snapshot) {
        if (activeRoom == null || !activeRoom.code().equals(snapshot.room().code())) {
            return;
        }
        boolean gameChanged = !activeRoom.gameId().equals(snapshot.room().gameId());
        activeRoom = snapshot.room();
        if (gameChanged) {
            currentGame = null;
            gameOverAnnounced = false;
            timeoutRequestInFlight.set(false);
            aiMoveInFlight.set(false);
            topMaterialLabel.setText("Sin capturas");
            bottomMaterialLabel.setText("Sin capturas");
        }
        renderGame(snapshot.game());
    }

    private void renderGame(Game game) {
        if (shouldIgnoreUpdate(game)) {
            return;
        }
        int previousMovesCount = currentGame == null ? -1 : currentGame.moves().size();
        State previousState = currentGame == null ? null : currentGame.state();
        int previousChatSize = currentGame == null ? -1 : currentGame.chatMessages().size();
        currentGame = game;
        boolean localIsWhite = activeRoom.whitePlayer().equals(localPlayer);
        Color localColor = localIsWhite ? Color.WHITE : Color.BLACK;
        boardPanel.setOrientation(localColor);
        boardPanel.setLocalColor(localColor);
        boolean active = game.state() == State.IN_PROGRESS;
        boolean hasOpponent = activeRoom.isFull() || game.lastTurnTimestamp() > 0L || !game.moves().isEmpty();
        boardPanel.setPlayable(active);
        Move lastMove = game.moves().isEmpty() ? null : game.moves().get(game.moves().size() - 1);
        boardPanel.render(game.position(), game.inCheck(), lastMove);
        updateActionButtons(game, active, hasOpponent);
        updateClocksDisplay();
        updateMaterialDisplay();
        String side = localIsWhite ? "BLANCAS" : "NEGRAS";
        String thinkingSuffix = isAiTurn(game) ? "  |  IA pensando jugada..." : "";
        statusLabel.setForeground(resolveStatusColor(game));
        statusLabel.setText("Sala: " + activeRoom.code()
                + "  |  Ritmo: " + game.timeControl().label()
                + "  |  Juegas con: " + side
                + "  |  Turno: " + game.position().turn()
                + thinkingSuffix
                + buildAlertBanner(game));
        movesArea.setText(formatMoves(game.moves()));
        if (game.chatMessages().size() != previousChatSize) {
            chatArea.setText(formatChat(game.chatMessages()));
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        }
        triggerSoundIfChanged(game, previousMovesCount, previousState);
        announceIfFinished(game);
        triggerAiMoveIfNeeded(game);
    }

    private void updateMaterialDisplay() {
        if (currentGame == null || activeRoom == null) {
            topMaterialLabel.setText("Sin capturas");
            bottomMaterialLabel.setText("Sin capturas");
            return;
        }
        MaterialSummary summary = MaterialSummary.from(currentGame.position().board(), currentGame.moves());
        boolean localIsWhite = activeRoom.whitePlayer().equals(localPlayer);
        topMaterialLabel.setText(localIsWhite ? summary.blackCapturedText() : summary.whiteCapturedText());
        bottomMaterialLabel.setText(localIsWhite ? summary.whiteCapturedText() : summary.blackCapturedText());
    }

    private boolean isAiTurn(Game game) {
        if (!vsAiMode || activeRoom == null || aiPlayerName == null || game.state() != State.IN_PROGRESS) {
            return false;
        }
        Color aiColor = activeRoom.whitePlayer().equals(aiPlayerName) ? Color.WHITE : Color.BLACK;
        return game.position().turn() == aiColor;
    }

    private void triggerAiMoveIfNeeded(Game game) {
        if (!isAiTurn(game) || !aiMoveInFlight.compareAndSet(false, true)) {
            return;
        }
        String roomCode = activeRoom.code();
        String gameId = game.id();
        String botName = aiPlayerName;
        AiDifficulty difficulty = activeAiDifficulty;

        CompletableFuture.supplyAsync(() -> {
            long start = System.currentTimeMillis();
            Optional<Move> chosen = aiEngine.chooseMove(game.position(), difficulty);
            long elapsed = System.currentTimeMillis() - start;
            long remainingPause = Math.max(0L, thinkingDelayMillis(difficulty) - elapsed);
            if (remainingPause > 0L) {
                try {
                    Thread.sleep(remainingPause);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
            if (chosen.isEmpty()) {
                return null;
            }
            Move move = chosen.get();
            return makeMove.execute(roomCode, botName, move.from(), move.to(), move.promotion());
        }).whenComplete((updated, error) -> SwingUtilities.invokeLater(() -> {
            aiMoveInFlight.set(false);
            if (error == null && updated != null && activeRoom != null && activeRoom.gameId().equals(gameId)) {
                renderGame(updated);
            }
        }));
    }

    private long thinkingDelayMillis(AiDifficulty difficulty) {
        long base = switch (difficulty) {
            case EASY -> 1_100L;
            case MEDIUM -> 1_600L;
            case HARD -> 2_100L;
        };
        return base + ThreadLocalRandom.current().nextLong(450L);
    }

    private void triggerSoundIfChanged(Game game, int previousMovesCount, State previousState) {
        if (previousMovesCount < 0) {
            return;
        }
        boolean moveAdded = game.moves().size() > previousMovesCount;
        boolean justFinished = game.state() == State.FINISHED && previousState != State.FINISHED;
        if (moveAdded || justFinished) {
            ChessSoundPlayer.playForGame(game);
        }
    }

    private String formatChat(List<ChatMessage> messages) {
        if (messages.isEmpty()) {
            return "Sin mensajes aún. ¡Saluda a tu rival!";
        }
        return messages.stream()
                .map(msg -> "[" + msg.formattedTime() + "] "
                        + (msg.color() == Color.WHITE ? "\u2654 " : "\u265A ")
                        + msg.sender() + ": " + msg.text())
                .collect(Collectors.joining("\n"));
    }

    private void updateClocksDisplay() {
        if (currentGame == null || activeRoom == null) {
            TimeControl selected = (TimeControl) timeControlCombo.getSelectedItem();
            long initial = selected != null ? selected.initialMillis() : 300_000L;
            topClockValue.setText(formatClock(initial));
            bottomClockValue.setText(formatClock(initial));
            return;
        }
        long now = System.currentTimeMillis();
        long whiteLeft = currentGame.remainingWhiteMillis(now);
        long blackLeft = currentGame.remainingBlackMillis(now);
        boolean localIsWhite = activeRoom.whitePlayer().equals(localPlayer);
        boolean running = currentGame.state() == State.IN_PROGRESS && currentGame.lastTurnTimestamp() > 0L;

        if (localIsWhite) {
            topClockTitle.setText(activeRoom.blackPlayer().orElse("Rival") + " (NEGRAS)");
            bottomClockTitle.setText(localPlayer + " (BLANCAS)");
            styleClockCard(topClockCard, topClockValue, blackLeft, running && currentGame.position().turn() == Color.BLACK);
            styleClockCard(bottomClockCard, bottomClockValue, whiteLeft, running && currentGame.position().turn() == Color.WHITE);
        } else {
            topClockTitle.setText(activeRoom.whitePlayer() + " (BLANCAS)");
            bottomClockTitle.setText(localPlayer + " (NEGRAS)");
            styleClockCard(topClockCard, topClockValue, whiteLeft, running && currentGame.position().turn() == Color.WHITE);
            styleClockCard(bottomClockCard, bottomClockValue, blackLeft, running && currentGame.position().turn() == Color.BLACK);
        }

        if (running && (whiteLeft == 0L || blackLeft == 0L)) {
            triggerServerTimeoutCheck();
        }
    }

    private void styleClockCard(JPanel card, JLabel valueLabel, long remainingMillis, boolean activeTurn) {
        valueLabel.setText(formatClock(remainingMillis));
        if (!activeTurn) {
            card.setBackground(CARD_BG);
            valueLabel.setForeground(TEXT_MUTED);
            return;
        }
        boolean lowTime = remainingMillis <= 15_000L;
        card.setBackground(lowTime ? CLOCK_LOW_BG : CLOCK_ACTIVE_BG);
        valueLabel.setForeground(lowTime ? ALERT_CHECK : TEXT_PRIMARY);
    }

    private String formatClock(long millis) {
        long clamped = Math.max(0L, millis);
        long totalSeconds = clamped / 1000L;
        long minutes = totalSeconds / 60L;
        long seconds = totalSeconds % 60L;
        if (clamped < 10_000L && clamped > 0L) {
            long tenths = (clamped % 1000L) / 100L;
            return String.format("%02d:%02d.%d", minutes, seconds, tenths);
        }
        return String.format("%02d:%02d", minutes, seconds);
    }

    private void triggerServerTimeoutCheck() {
        Room room = activeRoom;
        if (room == null || !timeoutRequestInFlight.compareAndSet(false, true)) {
            return;
        }
        CompletableFuture.supplyAsync(() -> checkTimeout.execute(room.code()))
                .whenComplete((game, error) -> {
                    timeoutRequestInFlight.set(false);
                    if (game != null) {
                        SwingUtilities.invokeLater(() -> renderGame(game));
                    }
                });
    }

    private boolean shouldIgnoreUpdate(Game incoming) {
        if (currentGame == null || !incoming.id().equals(currentGame.id())) {
            return false;
        }
        if (incoming.moves().size() < currentGame.moves().size()) {
            return true;
        }
        return incoming.moves().size() == currentGame.moves().size()
                && incoming.chatMessages().size() == currentGame.chatMessages().size()
                && incoming.state() == currentGame.state()
                && incoming.lastTurnTimestamp() == currentGame.lastTurnTimestamp()
                && incoming.drawOfferedBy().equals(currentGame.drawOfferedBy())
                && incoming.rematchRequestedBy().equals(currentGame.rematchRequestedBy())
                && incoming.nextGameId().equals(currentGame.nextGameId());
    }

    private java.awt.Color resolveStatusColor(Game game) {
        if (game.state() == State.FINISHED) {
            return ALERT_SUCCESS;
        }
        if (game.inCheck()) {
            return ALERT_CHECK;
        }
        if (game.drawOfferedBy().isPresent() || game.rematchRequestedBy().isPresent()) {
            return ALERT_GOLD;
        }
        return TEXT_PRIMARY;
    }

    private void updateActionButtons(Game game, boolean active, boolean hasOpponent) {
        Color localColor = activeRoom.whitePlayer().equals(localPlayer) ? Color.WHITE : Color.BLACK;
        if (!active) {
            drawButton.setEnabled(false);
            drawButton.setText("Ofrecer Tablas");
            drawButton.setBackground(BTN_SLATE);
            resignButton.setEnabled(false);
            resignButton.setBackground(BTN_SLATE);
            updateRematchButton(game, localColor);
            return;
        }
        rematchButton.setEnabled(false);
        rematchButton.setText("Revancha");
        rematchButton.setBackground(BTN_SLATE);

        resignButton.setEnabled(hasOpponent);
        resignButton.setBackground(hasOpponent ? BTN_CRIMSON : BTN_SLATE);

        Optional<Color> offeredBy = game.drawOfferedBy();
        if (offeredBy.isEmpty()) {
            drawButton.setEnabled(hasOpponent);
            drawButton.setText("Ofrecer Tablas");
            drawButton.setBackground(hasOpponent ? BTN_AMBER : BTN_SLATE);
        } else if (offeredBy.get() == localColor) {
            drawButton.setEnabled(false);
            drawButton.setText("Tablas ofrecidas...");
            drawButton.setBackground(BTN_SLATE);
        } else {
            drawButton.setEnabled(true);
            drawButton.setText("¡Aceptar Tablas!");
            drawButton.setBackground(BTN_EMERALD);
        }
    }

    private void updateRematchButton(Game game, Color localColor) {
        Optional<Color> requester = game.rematchRequestedBy();
        if (requester.isEmpty()) {
            rematchButton.setEnabled(true);
            rematchButton.setText("Revancha");
            rematchButton.setBackground(BTN_VIOLET);
        } else if (requester.get() == localColor) {
            rematchButton.setEnabled(false);
            rematchButton.setText("Revancha pedida...");
            rematchButton.setBackground(BTN_SLATE);
        } else {
            rematchButton.setEnabled(true);
            rematchButton.setText("¡Aceptar Revancha!");
            rematchButton.setBackground(BTN_EMERALD);
        }
    }

    private String buildAlertBanner(Game game) {
        if (game.state() == State.FINISHED) {
            Color localColor = activeRoom.whitePlayer().equals(localPlayer) ? Color.WHITE : Color.BLACK;
            String rematchNote = game.rematchRequestedBy()
                    .map(req -> req == localColor
                            ? " | Revancha solicitada..."
                            : " | ¡EL RIVAL PIDE REVANCHA! Pulsa '¡Aceptar Revancha!'")
                    .orElse("");
            return "   >>> " + finishHeadline(game) + rematchNote + " <<<";
        }
        if (game.lastTurnTimestamp() <= 0L) {
            return "   >>> Esperando rival (el reloj arrancará al unirse) <<<";
        }
        if (game.drawOfferedBy().isPresent()) {
            Color localColor = activeRoom.whitePlayer().equals(localPlayer) ? Color.WHITE : Color.BLACK;
            return game.drawOfferedBy().get() == localColor
                    ? "   >>> Oferta de tablas enviada <<<"
                    : "   >>> ¡EL RIVAL OFRECE TABLAS! Pulsa '¡Aceptar Tablas!' <<<";
        }
        return game.inCheck() ? "   >>> ¡ESTÁS EN JAQUE! <<<" : "";
    }

    private String finishHeadline(Game game) {
        if (game.isResignation()) {
            return "¡RENDICIÓN! Ganador: " + winnerLabel(game);
        }
        if (game.isTimeout()) {
            return "¡TIEMPO AGOTADO! Ganador: " + winnerLabel(game);
        }
        if (game.isCheckmate()) {
            return "¡JAQUE MATE! Ganador: " + winnerLabel(game);
        }
        return "¡TABLAS (" + drawReasonLabel(game.drawReason()) + ")!";
    }

    private void announceIfFinished(Game game) {
        if (game.state() != State.FINISHED || gameOverAnnounced) {
            return;
        }
        gameOverAnnounced = true;
        String message;
        if (game.isResignation()) {
            message = "La partida ha finalizado por rendición. Ganador: " + winnerLabel(game);
        } else if (game.isTimeout()) {
            message = "¡Tiempo agotado! Ganador: " + winnerLabel(game);
        } else if (game.isCheckmate()) {
            message = "¡Jaque mate! Ganador: " + winnerLabel(game);
        } else {
            message = "La partida ha terminado en tablas por " + drawReasonLabel(game.drawReason()) + ".";
        }
        JOptionPane.showMessageDialog(this, message, "Fin de la partida", JOptionPane.INFORMATION_MESSAGE);
    }

    private String drawReasonLabel(Game.DrawReason reason) {
        return switch (reason) {
            case STALEMATE -> "rey ahogado";
            case INSUFFICIENT_MATERIAL -> "insuficiencia de material";
            case THREEFOLD_REPETITION -> "triple repetición";
            case FIFTY_MOVE_RULE -> "regla de los 50 movimientos";
            case AGREEMENT -> "acuerdo mutuo";
            default -> "empate";
        };
    }

    private String winnerLabel(Game game) {
        return switch (game.result()) {
            case WHITE_WINS -> activeRoom.whitePlayer() + " (BLANCAS)";
            case BLACK_WINS -> activeRoom.blackPlayer().orElse("Negras") + " (NEGRAS)";
            default -> "Empate";
        };
    }

    private String formatMoves(List<Move> moves) {
        return IntStream.iterate(0, i -> i < moves.size(), i -> i + 2)
                .mapToObj(i -> formatTurnPair(i / 2 + 1, moves, i))
                .collect(Collectors.joining("\n"));
    }

    private String formatTurnPair(int turnNumber, List<Move> moves, int index) {
        String whiteMove = moves.get(index).san();
        String blackMove = index + 1 < moves.size() ? "  " + moves.get(index + 1).san() : "";
        return String.format("%2d. %-7s%s", turnNumber, whiteMove, blackMove);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}