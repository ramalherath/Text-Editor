package edu.curtin.texteditor;

import java.text.Normalizer;
import java.util.Objects;

import editor.EditorFunctionKey;
import editor.TextEditorAPI;
import editor.TextEditorPlugin;

public class FindPlugin implements TextEditorPlugin {
    private TextEditorAPI api;

    @Override
    public String getName() {
        return "Find";
    }

    @Override
    public void initialise(TextEditorAPI editorAPI) {
        api = Objects.requireNonNull(editorAPI);
        api.addButton("Find", this::findNext);
        api.addFunctionKeyHandler(EditorFunctionKey.F3, this::findNext);
    }

    private void findNext() {
        int startPosition = api.getCaretPosition();
        String searchTerm = api.askForString("Find:");

        if (searchTerm == null || searchTerm.isEmpty()) {
            return;
        }

        String document = api.getText();
        String normalizedDocument = Normalizer.normalize(document, Normalizer.Form.NFKC);

        String normalizedTerm = Normalizer.normalize(searchTerm, Normalizer.Form.NFKC);

        int matchPosition = normalizedDocument.indexOf(normalizedTerm,
                Math.min(startPosition, normalizedDocument.length()));

        if (matchPosition >= 0) {
            int matchEnd = matchPosition + normalizedTerm.length();
            api.selectRange(matchPosition, matchEnd);
        }
    }
}
