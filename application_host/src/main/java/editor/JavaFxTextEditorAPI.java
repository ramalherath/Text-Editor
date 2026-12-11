package editor;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;

public class JavaFxTextEditorAPI implements TextEditorAPI {
    private final TextArea editor;
    private final HBox pluginButtonBar;
    private final Map<EditorFunctionKey, Runnable> functionKeyHandlers = new EnumMap<>(EditorFunctionKey.class);

    public JavaFxTextEditorAPI(TextArea editor, HBox pluginButtonBar) {
        this.editor = Objects.requireNonNull(editor);
        this.pluginButtonBar = Objects.requireNonNull(pluginButtonBar);
        editor.addEventFilter(KeyEvent.KEY_PRESSED, this::handleFunctionKey);
    }

    @Override
    public String getText() {
        return editor.getText();
    }

    @Override
    public void setText(String text) {
        editor.setText(Objects.requireNonNull(text));
    }

    @Override
    public int getCaretPosition() {
        return editor.getCaretPosition();
    }

    @Override
    public void setCaretPosition(int position) {
        int safePosition = Math.max(0, Math.min(position, editor.getLength()));
        editor.positionCaret(safePosition);
    }

    @Override
    public String getSelectedText() {
        return editor.getSelectedText();
    }

    @Override
    public int getSelectionStart() {
        return editor.getSelection().getStart();
    }

    @Override
    public int getSelectionEnd() {
        return editor.getSelection().getEnd();
    }

    @Override
    public void selectRange(int start, int end) {
        int safeStart = Math.max(0, Math.min(start, editor.getLength()));
        int safeEnd = Math.max(0, Math.min(end, editor.getLength()));
        editor.selectRange(safeStart, safeEnd);
    }

    @Override
    public void replaceSelection(String replacement) {
        editor.replaceSelection(Objects.requireNonNull(replacement));
    }

    @Override
    public void insertAtCaret(String text) {
        Objects.requireNonNull(text);
        int caret = editor.getCaretPosition();
        editor.insertText(caret, text);
        editor.positionCaret(caret + text.length());
    }

    @Override
    public String askForString(String prompt) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Editor");
        dialog.setHeaderText(null);
        dialog.setContentText(prompt);
        return dialog.showAndWait().orElse(null);
    }

    @Override
    public void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void addButton(String label, Runnable action) {
        Objects.requireNonNull(action);
        Button button = new Button(label);
        button.setOnAction(event -> action.run());
        pluginButtonBar.getChildren().add(button);
    }

    @Override
    public void addTextChangeListener(Consumer<String> listener) {
        Objects.requireNonNull(listener);
        editor.textProperty().addListener((observable, oldText, newText) -> listener.accept(newText));
    }

    @Override
    public void addFunctionKeyHandler(EditorFunctionKey key, Runnable action) {
        functionKeyHandlers.put(Objects.requireNonNull(key), Objects.requireNonNull(action));
    }

    @Override 
    public String getFormattedCurrentDateTime(){
        return LanguageManager.formatDateTime(LocalDateTime.now());
    }

    private void handleFunctionKey(KeyEvent event) {
        if (event.isAltDown() || event.isControlDown() || event.isShiftDown() || event.isMetaDown()) {
            return;
        }

        EditorFunctionKey key = toFunctionKey(event.getCode());
        if (key == null) {
            return;
        }

        Runnable handler = functionKeyHandlers.get(key);
        if (handler != null) {
            handler.run();
            event.consume();
        }
    }

    private EditorFunctionKey toFunctionKey(KeyCode code) {
        try {
            return EditorFunctionKey.valueOf(code.getName());
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
