package editor;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class FileManager {
    private static final List<String> ENCODINGS = List.of("UTF-8", "UTF-16", "UTF-32");

    private FileManager() {

    }

    public static Path openFile(Stage stage, TextArea editor) throws IOException {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(LanguageManager.text("dialog.openTitle"));

        java.io.File selectedFile = chooser.showOpenDialog(stage);

        if (selectedFile == null) {
            return null;
        }

        Optional<String> encoding = chooseEncoding();

        if (encoding.isEmpty()) {
            return null;
        }

        Charset charset = Charset.forName(encoding.get());
        Path path = selectedFile.toPath();
        String contents = Files.readString(path, charset);

        editor.setText(contents);
        editor.positionCaret(0);

        return path;
    }

    public static Path saveFile(Stage stage, TextArea editor, Path currentFile) throws IOException {
        Path target = currentFile;

        if (target == null) {
            FileChooser chooser = new FileChooser();
            chooser.setTitle(LanguageManager.text("dialog.saveTitle"));

            java.io.File selectedFile = chooser.showSaveDialog(stage);

            if (selectedFile == null) {
                return null;
            }

            target = selectedFile.toPath();
        }

        Optional<String> encoding = chooseEncoding();
        if (encoding.isEmpty()) {
            return null;
        }
        Charset charset = Charset.forName(encoding.get());
        Files.writeString(target, editor.getText(), charset);

        return target;

    }

    private static Optional<String> chooseEncoding() {

        ChoiceDialog<String> dialog = new ChoiceDialog<>("UTF-8", ENCODINGS);

        dialog.setTitle(LanguageManager.text("dialog.encodingTitle"));
        dialog.setHeaderText(LanguageManager.text("dialog.encodingHeader"));
        dialog.setContentText(LanguageManager.text("dialog.encodingLabel"));

        return dialog.showAndWait();
    }
}
