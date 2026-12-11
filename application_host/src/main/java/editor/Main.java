package editor;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import editor.keymap.KeymapController;
import editor.keymap.KeymapEntry;
import editor.keymap.KeymapLoader;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class Main extends Application {

    private TextArea editor;
    private Stage stage;
    private Path currentFile;

    private static Logger logger = Logger.getLogger(Main.class.getName());

    @Override
    public void start(Stage primaryStage) {
        LanguageManager.initialise(getParameters().getRaw());

        stage = primaryStage;
        editor = new TextArea();
        editor.setWrapText(false);

        HBox pluginButtonBar = new HBox(10);
        JavaFxTextEditorAPI api = new JavaFxTextEditorAPI(editor, pluginButtonBar);
        PluginManager pluginManager = new PluginManager(api);

        ScriptManager scriptManager = new ScriptManager(api);
        primaryStage.setOnCloseRequest(event -> {
            try {
                pluginManager.close();
            } catch (IOException exception) {
                logger.log(Level.SEVERE, "An unexpected error occured", exception);
            }

            scriptManager.close();

        });

        Button extensionsButton = new Button("Manage extensions");

        extensionsButton.setOnAction(event -> {
            ExtensionManagerDialog extensionDialog = new ExtensionManagerDialog(primaryStage, pluginManager,
                    scriptManager);
            extensionDialog.show();

        });

        pluginButtonBar.getChildren().add(extensionsButton);

        try {
            List<KeymapEntry> entries = KeymapLoader.load();
            KeymapController.install(editor, entries);
        } catch (IOException | IllegalArgumentException exception) {
            logger.log(Level.SEVERE, "An unexpected error occured", exception);
        }

        MenuBar menuBar = new MenuBar();
        Menu filMenu = new Menu(LanguageManager.text("menu.file"));

        MenuItem openItem = new MenuItem(LanguageManager.text("menu.open"));
        MenuItem saveItem = new MenuItem(LanguageManager.text("menu.save"));
        MenuItem saveAsItem = new MenuItem(LanguageManager.text("menu.saveAs"));

        openItem.setOnAction(event -> openFile());
        saveItem.setOnAction(event -> saveFile());
        saveAsItem.setOnAction(event -> saveAsFile());

        filMenu.getItems().addAll(openItem, saveItem, saveAsItem);

        menuBar.getMenus().add(filMenu);

        BorderPane root = new BorderPane();
        root.setTop(menuBar);
        root.setCenter(editor);
        root.setBottom(pluginButtonBar);
        Scene scene = new Scene(root, 500, 500);

        stage.setTitle(LanguageManager.text("app.title"));
        stage.setScene(scene);
        stage.show();
    }

    private void openFile() {
        try {
            Path openedFile = FileManager.openFile(stage, editor);

            if (openedFile != null) {
                currentFile = openedFile;
                updateTitle();
            }
        } catch (IOException exception) {
            showError(LanguageManager.text("error.open"), exception);
        }
    }

    private void saveFile() {
        try {
            Path savedFile = FileManager.saveFile(stage, editor, currentFile);

            if (savedFile != null) {
                currentFile = savedFile;
                updateTitle();
            }
        } catch (IOException exception) {
            showError(LanguageManager.text("error.save"), exception);
        }
    }

    private void saveAsFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(LanguageManager.text("dialog.saveTitle"));

        java.io.File selectedFile = chooser.showSaveDialog(stage);

        if (selectedFile == null) {
            return;
        }

        try {
            Path savedFile = FileManager.saveFile(stage, editor, selectedFile.toPath());

            if (savedFile != null) {
                currentFile = savedFile;
                updateTitle();
            }
        } catch (IOException exception) {
            showError(LanguageManager.text("error.save"), exception);
        }
    }

    private void updateTitle() {
        if (currentFile == null) {
            stage.setTitle(LanguageManager.text("app.title"));
        } else {
            stage.setTitle(currentFile.getFileName().toString());
        }
    }

    private void showError(String messag, Exception exception) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(LanguageManager.text("app.title"));
        alert.setHeaderText(messag);
        alert.setContentText(exception.getMessage());
        alert.showAndWait();
    }

    public static void main(String[] args) {
        Application.launch(args);
    }
}
