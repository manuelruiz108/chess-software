package software.ulpgc.chess.infrastructure.adapters;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.ports.out.Input;
import java.util.Map;

public final class JavalinContextInput implements Input {
    private final Context context;
    private final Map<String, String> fields;

    public JavalinContextInput(Context context, Map<String, String> fields) {
        this.context = context;
        this.fields = fields;
    }

    @Override
    public String param(String key) {
        String pathParam = context.pathParamMap().get(key);
        return pathParam != null ? pathParam : fields.get(key);
    }

    @Override
    public String body() {
        return context.body();
    }
}