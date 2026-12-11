package editor;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ScriptManager implements AutoCloseable {
    private TextEditorAPI api;
    private List<ScriptRunner> loadedScripts = new ArrayList<>();

    public ScriptManager(TextEditorAPI api) {
        this.api = Objects.requireNonNull(api);
    }

    public void loadScripts(Path scriPath) throws IOException {
        ScriptRunner runner = new ScriptRunner(scriPath, api);
        loadedScripts.add(runner);
    }

    public List<String> getLoadedScriptNames() {
        return loadedScripts.stream().map(ScriptRunner::getName).toList();
    }

    @Override
    public void close() {
        for (ScriptRunner runner : loadedScripts) {
            runner.close();
        }
        loadedScripts.clear();
    }
}
