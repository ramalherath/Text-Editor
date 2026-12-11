package editor;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.PolyglotException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public class ScriptRunner implements AutoCloseable {
    private Context context;
    private Path scriptPath;

    public ScriptRunner(Path scriptPath, TextEditorAPI api) throws IOException {
        this.scriptPath = Objects.requireNonNull(scriptPath);
        Objects.requireNonNull(api);

        String scriptCode = Files.readString(scriptPath, StandardCharsets.UTF_8);

        context = Context.newBuilder("js").allowAllAccess(true).build();

        try {
            context.getBindings("js").putMember("app", api);
            context.eval("js", scriptCode);
        } catch (PolyglotException exception) {
            context.close();
            throw exception;
        }
    }

    public String getName() {
        Path fileName = scriptPath.getFileName();
        return fileName == null ? scriptPath.toString() : fileName.toString();
    }

    @Override
    public void close() {
        context.close();
    }

}
