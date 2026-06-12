package app.sentiment;

import app.model.SentimentLabel;
import app.model.SentimentResult;
import app.preprocessing.TextPreprocessor;

import java.util.Set;

public class KeywordSentimentAnalyzer implements SentimentAnalyzer {
    private final TextPreprocessor preprocessor;
    private final Set<String> positiveKeywords = Set.of(
            "cam on", "biet on", "doan ket", "ho tro", "cuu tro", "kip thoi",
            "on dinh", "khoi phuc", "tot", "tuyet voi", "yen tam", "ung ho"
    );
    private final Set<String> negativeKeywords = Set.of(
            "lo lang", "thiet hai", "mat dien", "ngap", "gian doan", "hu hong",
            "toc mai", "co lap", "khan cap", "kho khan", "sat lo", "rat buon",
            "lut", "lu lut", "bi lut", "dang bi lut", "cuu toi", "cuu voi",
            "can cuu", "mac ket", "nguy hiem", "mat tich", "can ho tro khan cap"
    );

    public KeywordSentimentAnalyzer(TextPreprocessor preprocessor) {
        this.preprocessor = preprocessor;
    }

    @Override
    public SentimentResult analyze(String rawText) {
        String normalized = preprocessor.process(rawText);
        int positiveScore = countMatches(normalized, positiveKeywords);
        int negativeScore = countMatches(normalized, negativeKeywords);

        if (positiveScore > negativeScore) {
            return new SentimentResult(SentimentLabel.POSITIVE, positiveScore - negativeScore, normalized);
        }
        if (negativeScore > positiveScore) {
            return new SentimentResult(SentimentLabel.NEGATIVE, negativeScore - positiveScore, normalized);
        }
        return new SentimentResult(SentimentLabel.NEUTRAL, 0, normalized);
    }

    private int countMatches(String text, Set<String> keywords) {
        int count = 0;
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                count++;
            }
        }
        return count;
    }
}
