package editor;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PluginManager implements AutoCloseable {
    private TextEditorAPI api;
    private List<TextEditorPlugin> loadedPlugins = new ArrayList<>();
    private List<URLClassLoader> pluginClassLoaders = new ArrayList<>();

    public PluginManager(TextEditorAPI api) {
        this.api = Objects.requireNonNull(api);
    }

    public void loadPlugin(String className) throws ReflectiveOperationException {
        Class<?> pluginClass = Class.forName(className);

        if (!TextEditorPlugin.class.isAssignableFrom(pluginClass)) {
            throw new IllegalArgumentException(className + "Does not implement Texteditor plugin");
        }

        TextEditorPlugin plugin = (TextEditorPlugin) pluginClass.getDeclaredConstructor().newInstance();

        plugin.initialise(api);
        loadedPlugins.add(plugin);
    }

    public List<String> getLoadedPluginNames() {
        return loadedPlugins.stream().map(TextEditorPlugin::getName).toList();
    }

    public void loadPluginFromJar(Path jarPath, String className) throws ReflectiveOperationException, IOException {
        URL jarUrl = jarPath.toUri().toURL();
        URLClassLoader loader = new URLClassLoader(new URL[] { jarUrl }, TextEditorPlugin.class.getClassLoader());
        
        try {
            Class<?> pluginClass = Class.forName(className, true, loader);

            if (!TextEditorPlugin.class.isAssignableFrom(pluginClass)) {
                throw new IllegalArgumentException(className + "does not implement text editor plugin");
            }

            TextEditorPlugin plugin = (TextEditorPlugin) pluginClass.getDeclaredConstructor().newInstance();
            plugin.initialise(api);
            loadedPlugins.add(plugin);
            pluginClassLoaders.add(loader);
        } catch (ReflectiveOperationException | IllegalArgumentException exception) {
            loader.close();
            throw exception;
        }
    }

    @Override
    public void close() throws IOException {
        IOException failure = null;
        for (URLClassLoader loader : pluginClassLoaders) {
            try {
                loader.close();
            } catch (IOException exception) {
                if (failure == null) {
                    failure = exception;
                } else {
                    failure.addSuppressed(exception);
                }
            }
        }
        pluginClassLoaders.clear();
        if (failure != null) {
            throw failure;
        }
    }
}
