package editor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class LanguageManager {

    private static Locale locale = Locale.getDefault();

    private static ResourceBundle labels = loadLabels(locale);

    private LanguageManager() {

    }

    public static void initialise(List<String> arguments) {
        if (arguments.isEmpty()) {
            locale = Locale.getDefault();
        } else {
            locale = Locale.forLanguageTag(arguments.get(0));
        }
        labels = loadLabels(locale);
    }

    public static String text(String key) {
        return labels.getString(key);
    }

    public static Locale locale() {
        return locale;
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM).withLocale(locale);

        return formatter.format(dateTime);
    }

    private static ResourceBundle loadLabels(Locale selectedLocale) {
        return ResourceBundle.getBundle("editor.labels", selectedLocale,
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_DEFAULT));
    }
}
