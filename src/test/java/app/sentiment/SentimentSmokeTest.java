package app.sentiment;

import app.model.SentimentLabel;
import app.preprocessing.DefaultTextPreprocessor;

public class SentimentSmokeTest {
    public static void main(String[] args) {
        KeywordSentimentAnalyzer analyzer = new KeywordSentimentAnalyzer(new DefaultTextPreprocessor());
        SentimentLabel label = analyzer.analyze("cuu toi, cho toi dang bi lut").getLabel();
        if (label != SentimentLabel.NEGATIVE) {
            throw new IllegalStateException("Expected NEGATIVE but got " + label);
        }
        System.out.println(label);
    }
}
