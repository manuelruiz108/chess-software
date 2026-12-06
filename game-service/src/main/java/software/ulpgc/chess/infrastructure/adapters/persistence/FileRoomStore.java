package software.ulpgc.chess.infrastructure.adapters.persistence;

import software.ulpgc.chess.architecture.model.Room;
import software.ulpgc.chess.architecture.ports.out.RoomStore;
import software.ulpgc.chess.infrastructure.adapters.JsonGameCodec;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public final class FileRoomStore implements RoomStore {
    private final Path directory;
    private final JsonGameCodec codec;

    public FileRoomStore(Path directory, JsonGameCodec codec) {
        this.directory = directory;
        this.codec = codec;
    }

    @Override
    public void save(Room room) {
        try {
            Files.createDirectories(directory);
            Files.writeString(fileOf(room.code()), codec.serialize(room));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public Optional<Room> load(String code) {
        Path file = fileOf(code);
        return Files.exists(file) ? Optional.of(read(file)) : Optional.empty();
    }

    @Override
    public List<Room> loadAll() {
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

    private Room read(Path path) {
        try {
            return codec.deserializeRoom(Files.readString(path));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Path fileOf(String code) {
        return directory.resolve(code.toUpperCase() + ".json");
    }
}