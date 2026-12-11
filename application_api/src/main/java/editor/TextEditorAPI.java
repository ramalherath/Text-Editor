package editor;

import java.util.function.Consumer;

public interface TextEditorAPI {

    String getText();

    void setText(String text);

    int getCaretPosition();

    void setCaretPosition(int position);

    String getSelectedText();

    int getSelectionStart();

    int getSelectionEnd();

    void selectRange(int start, int end);

    void replaceSelection(String replacement);

    void insertAtCaret(String text);

    String askForString(String prompt);

    void showMessage(String title, String message);

    void addButton(String label, Runnable action);

    void addTextChangeListener(Consumer<String> listener);

    void addFunctionKeyHandler(EditorFunctionKey key, Runnable action);

    String getFormattedCurrentDateTime();

}