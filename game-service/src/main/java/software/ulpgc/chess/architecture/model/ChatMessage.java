package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.model.board.Color;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public record ChatMessage(String sender, Color color, String text, long timestamp) {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    public static ChatMessage of(String sender, Color color, String text, long timestamp) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("El mensaje no puede estar vacío");
        }
        String trimmed = text.trim();
        if (trimmed.length() > 240) {
            trimmed = trimmed.substring(0, 240);
        }
        return new ChatMessage(sender, color, trimmed, timestamp);
    }

    public String formattedTime() {
        return Instant.ofEpochMilli(timestamp)
                .atZone(ZoneId.systemDefault())
                .toLocalTime()
                .format(TIME_FORMAT);
    }
}