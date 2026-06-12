package app.preprocessing;

import java.text.Normalizer;
import java.util.Locale;

public class DefaultTextPreprocessor implements TextPreprocessor {
    @Override
    public String process(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return "";
        }

        String text = rawText.toLowerCase(Locale.ROOT);
        text = text.replaceAll("https?://\\S+", " ");
        text = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        text = text.replace('đ', 'd');
        text = text.replaceAll("[^a-z0-9\\s#]", " ");
        text = text.replaceAll("\\s+", " ").trim();
        return text;
    }
}
