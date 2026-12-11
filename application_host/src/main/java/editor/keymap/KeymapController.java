package editor.keymap;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class KeymapController {
    private KeymapController() {

    }

    public static void install(TextArea editor, List<KeymapEntry> entries) {
        Objects.requireNonNull(editor);
        Objects.requireNonNull(entries);

        editor.addEventFilter(KeyEvent.KEY_PRESSED, event -> handleKeyPressed(editor, entries, event));
    }

    private static void handleKeyPressed(TextArea editor, List<KeymapEntry> entries, KeyEvent event) {
        for (KeymapEntry entry : entries) {
            KeyCode expectedKey = KeyCode.getKeyCode(String.valueOf(entry.key()).toUpperCase(Locale.ROOT));

            if (expectedKey != event.getCode() || !matchesModifiers(entry, event)) {
                continue;
            }

            execute(editor, entry);
            event.consume();
            return;
        }
    }

    private static boolean matchesModifiers(KeymapEntry entry, KeyEvent event) {
        return entry.modifiers().contains("ctrl") == event.isControlDown()
                && entry.modifiers().contains("shift") == event.isShiftDown()
                && entry.modifiers().contains("alt") == event.isAltDown();
    }

    private static void execute(TextArea editor, KeymapEntry entry) {
        String document = editor.getText();
        int caret = editor.getCaretPosition();

        int position;

        if ("start of line".equals(entry.location())) {
            position = document.lastIndexOf('\n', caret - 1) + 1;
        } else {
            position = caret;
        }

        if ("insert".equals(entry.action())) {
            editor.insertText(position, entry.text());
            editor.positionCaret(caret + entry.text().length());
        } else if ("delete".equals(entry.action())) {
            deleteIfPresent(editor, document, entry, position, caret);
        }
    }

    private static void deleteIfPresent(TextArea editor, String document, KeymapEntry entry, int position, int caret) {
        String text = entry.text();
        if (text.isEmpty() || position + text.length() > document.length() || !document.startsWith(text, position)) {
            return;
        }

        editor.deleteText(position, position + text.length());

        int newCaret;

        if ("start of line".equals(entry.location())) {
            newCaret = caret >= position + text.length() ? caret - text.length() : position;
        } else {
            newCaret = position;
        }
        editor.positionCaret(Math.max(0, newCaret));
    }
}
