package app.sentiment;

import app.model.SentimentResult;

public interface SentimentAnalyzer {
    SentimentResult analyze(String rawText);
}
