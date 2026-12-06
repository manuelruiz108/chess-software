package software.ulpgc.chess.infrastructure.adapters;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.ports.out.Output;

public final class JavalinContextOutput implements Output {
    private final Context context;

    public JavalinContextOutput(Context context) {
        this.context = context;
    }

    @Override
    public Output status(int code) {
        context.status(code);
        return this;
    }

    @Override
    public void send(String payload) {
        context.contentType("application/json").result(payload);
    }
}