package software.ulpgc.chess.architecture.ports.out;

public interface Output {
    Output status(int code);
    void send(String payload);
}