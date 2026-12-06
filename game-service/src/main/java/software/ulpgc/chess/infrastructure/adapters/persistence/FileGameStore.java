package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.Game;
import software.ulpgc.chess.architecture.ports.out.GameDeserializer;
import software.ulpgc.chess.architecture.ports.out.GameSerializer;
import software.ulpgc.chess.architecture.ports.out.GameStore;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public final class FileGameStore implements GameStore {
    private final Path directory;
    private final GameSerializer serializer;
    private final GameDeserializer deserializer;

    public FileGameStore(Path directory, GameSerializer serializer, GameDeserializer deserializer) {
        this.directory = directory;
        this.serializer = serializer;
        this.deserializer = deserializer;
    }

    @Override
    public void save(Game game) {
        try {
            Files.createDirectories(directory);
            Files.writeString(fileOf(game.id()), serializer.serialize(game));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public Optional<Game> load(String id) {
        Path file = fileOf(id);
        return Files.exists(file) ? Optional.of(read(file)) : Optional.empty();
    }

    @Override
    public List<Game> loadAll() {
        if (!Files.exists(directory)) {
            return List.of();
        }
        try (Stream<Path> paths = Files.list(directory)) {
            return paths.filter(path -> path.toString().endsWith(".json"))
                    .map(this::read)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Game read(Path path) {
        try {
            return deserializer.deserialize(Files.readString(path));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Path fileOf(String id) {
        return directory.resolve(id + ".json");
    }
}