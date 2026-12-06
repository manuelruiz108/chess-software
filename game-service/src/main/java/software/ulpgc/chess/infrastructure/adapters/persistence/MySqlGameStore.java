package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.out.GameDeserializer;
import software.ulpgc.chess.architecture.ports.out.GameSerializer;
import software.ulpgc.chess.architecture.ports.out.GameStore;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class MySqlGameStore implements GameStore {
    private final String url;
    private final String user;
    private final String password;
    private final GameSerializer serializer;
    private final GameDeserializer deserializer;

    public MySqlGameStore(String url, String user, String password, GameSerializer serializer, GameDeserializer deserializer) {
        this.url = url;
        this.user = user;
        this.password = password;
        this.serializer = serializer;
        this.deserializer = deserializer;
        initializeTable();
    }

    @Override
    public void save(Game game) {
        String sql = "REPLACE INTO games (id, payload) VALUES (?, ?)";
        try (Connection connection = connect(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, game.id());
            statement.setString(2, serializer.serialize(game));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public Optional<Game> load(String id) {
        String sql = "SELECT payload FROM games WHERE id = ?";
        try (Connection connection = connect(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            ResultSet result = statement.executeQuery();
            return result.next() ? Optional.of(deserializer.deserialize(result.getString("payload"))) : Optional.empty();
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public List<Game> loadAll() {
        String sql = "SELECT payload FROM games";
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            ResultSet result = statement.executeQuery(sql);
            List<Game> games = new ArrayList<>();
            while (result.next()) {
                games.add(deserializer.deserialize(result.getString("payload")));
            }
            return games;
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    private void initializeTable() {
        String sql = "CREATE TABLE IF NOT EXISTS games (id VARCHAR(64) PRIMARY KEY, payload TEXT NOT NULL)";
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}