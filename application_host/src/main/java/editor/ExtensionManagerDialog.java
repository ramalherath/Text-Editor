package editor;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class ExtensionManagerDialog {
    private Stage owner;
    private PluginManager pluginManager;
    private ScriptManager scriptManager;
    private ObservableList<String> extensions = FXCollections.observableArrayList();

    public ExtensionManagerDialog(Stage owner, PluginManager pluginManager, ScriptManager scriptManager) {
        this.owner = owner;
        this.pluginManager = pluginManager;
        this.scriptManager = scriptManager;
    }

    public void show() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Extension manager");
        dialog.initOwner(owner);

        ListView<String> extensionList = new ListView<>(extensions);
        refreshList();

        Button loadPluginButton = new Button("Load plugin");
        Button loadScriptButton = new Button("Load script");
        Button loadJarButton = new Button("Load jar plugin");

        loadPluginButton.setOnAction(event -> {
            loadPlugin();
            refreshList();
        });

        loadScriptButton.setOnAction(event -> {
            loadScript();
            refreshList();
        });

        loadJarButton.setOnAction(event -> {
            loadPluginFromJar();
            refreshList();
        });

        HBox buttons = new HBox(10, loadPluginButton, loadScriptButton, loadJarButton);
        VBox content = new VBox(10, extensionList, buttons);
        content.setPrefSize(500, 300);

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(javafx.scene.control.ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private void refreshList() {
        extensions.clear();

        List<String> plugins = pluginManager.getLoadedPluginNames();
        for (String name : plugins) {
            extensions.add("plugin: " + name);
        }

        List<String> scripts = scriptManager.getLoadedScriptNames();
        for (String name : scripts) {
            extensions.add("script" + name);
        }
    }

    private void loadPlugin() {
        TextInputDialog input = new TextInputDialog();
        input.setTitle("Load plugin");
        input.setHeaderText("Enter the plugins fully qualified class name");
        input.setContentText("Class name: ");

        Optional<String> result = input.showAndWait();

        if (result.isEmpty() || result.get().isBlank()) {
            return;
        }

        try {
            pluginManager.loadPlugin(result.get().trim());
        } catch (ReflectiveOperationException | IllegalArgumentException | LinkageError exception) {
            showError("Could not load plugin", exception.getMessage());
        }
    }

    private void loadScript() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Load javascript script");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Javascript files", "*.js"));

        File file = chooser.showOpenDialog(owner);
        if (file == null) {
            return;
        }

        try {
            scriptManager.loadScripts(file.toPath());
        } catch (IOException exception) {
            showError("Could not load script", exception.getMessage());
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(owner);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message == null ? "An unexpected error occured" : message);
        alert.showAndWait();
    }

    private void loadPluginFromJar() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("select plugin Jar");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Jar files", "*.jar"));
        File jarFile = chooser.showOpenDialog(owner);
        if (jarFile == null) {
            return;
        }

        TextInputDialog input = new TextInputDialog();
        input.setTitle("Plugin entry");
        input.setHeaderText("Enter the plugin' s fully qualified class name");
        input.setContentText("Class name");

        Optional<String> result = input.showAndWait();
        if (result.isEmpty() | result.get().isBlank()) {
            return;
        }

        try {
            pluginManager.loadPluginFromJar(jarFile.toPath(), result.get().trim());

        } catch (ReflectiveOperationException | IOException | IllegalArgumentException exception) {
            showError("Could not load plugin Jar", exception.getMessage());
        }
    }
}
