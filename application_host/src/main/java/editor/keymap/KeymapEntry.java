package editor.keymap;

import java.util.Set;

public record KeymapEntry(Set<String> modifiers, char key, String action, String text, String location) {

}
