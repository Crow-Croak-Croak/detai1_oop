package app.model;

public class SentimentResult {
    private final SentimentLabel label;
    private final double score;
    private final String normalizedText;

    public SentimentResult(SentimentLabel label, double score, String normalizedText) {
        this.label = label;
        this.score = score;
        this.normalizedText = normalizedText;
    }

    public SentimentLabel getLabel() {
        return label;
    }

    public double getScore() {
        return score;
    }

    public String getNormalizedText() {
        return normalizedText;
    }
}
