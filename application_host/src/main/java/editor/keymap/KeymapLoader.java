package editor.keymap;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Recognizer;

import editor.keymap.KeymapParser.KeyCombinationContext;
import editor.keymap.KeymapParser.LineContext;

public class KeymapLoader {
    private KeymapLoader() {

    }

    public static List<KeymapEntry> load() throws IOException {
        InputStream input = KeymapLoader.class.getResourceAsStream("/editor/keymap.txt");

        if (input == null) {
            throw new IOException("Could not find keympa.txt");
        }

        try (input) {
            KeymapLexer lexer = new KeymapLexer(CharStreams.fromStream(input, StandardCharsets.UTF_8));
            KeymapParser parser = new KeymapParser(new CommonTokenStream(lexer));

            BaseErrorListener errorListener = new BaseErrorListener() {
                @Override
                public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line,
                        int charPositionInLine, String message, RecognitionException exception) {
                    throw new IllegalArgumentException(
                            "Invalid keymap at line" + line + ", column" + charPositionInLine + ":" + message);
                }
            };

            lexer.removeErrorListeners();
            lexer.addErrorListener(errorListener);
            parser.removeErrorListeners();
            parser.addErrorListener(errorListener);

            KeymapParser.KeymapContext tree = parser.keymap();
            List<KeymapEntry> entries = new ArrayList<>();

            for (LineContext line : tree.line()) {
                KeyCombinationContext combination = line.keyCombination();

                Set<String> modifiers = new HashSet<>();

                combination.modifier().forEach(modifier -> modifiers.add(modifier.getText()));

                char key = combination.LETTER().getText().charAt(0);

                String action = line.action().getText();

                String quotedText = line.STRING().getText();

                String text = quotedText.substring(1, quotedText.length() - 1);

                String location;

                if (line.location().START() != null) {
                    location = "start of line";
                } else {
                    location = "caret";
                }

                entries.add(new KeymapEntry(Set.copyOf(modifiers), key, action, text, location));
            }
            return List.copyOf(entries);

        }
    }
}
