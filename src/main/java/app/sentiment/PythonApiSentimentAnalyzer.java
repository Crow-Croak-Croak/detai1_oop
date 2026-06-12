package app.sentiment;

import app.model.SentimentLabel;
import app.model.SentimentResult;

public class PythonApiSentimentAnalyzer implements SentimentAnalyzer {
    @Override
    public SentimentResult analyze(String rawText) {
        throw new UnsupportedOperationException(
                "Chua cau hinh API Python. Class nay la diem thay the KeywordSentimentAnalyzer sau nay."
        );
    }

    protected SentimentResult mapApiResponse(String label, double score, String normalizedText) {
        SentimentLabel sentimentLabel = switch (label.toUpperCase()) {
            case "POSITIVE" -> SentimentLabel.POSITIVE;
            case "NEGATIVE" -> SentimentLabel.NEGATIVE;
            default -> SentimentLabel.NEUTRAL;
        };
        return new SentimentResult(sentimentLabel, score, normalizedText);
    }
}
