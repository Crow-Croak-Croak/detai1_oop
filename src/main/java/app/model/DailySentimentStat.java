package app.model;

import java.time.LocalDate;

public class DailySentimentStat {
    private final LocalDate date;
    private int positiveCount;
    private int negativeCount;
    private int neutralCount;

    public DailySentimentStat(LocalDate date) {
        this.date = date;
    }

    public void add(SentimentLabel label) {
        switch (label) {
            case POSITIVE -> positiveCount++;
            case NEGATIVE -> negativeCount++;
            case NEUTRAL -> neutralCount++;
        }
    }

    public LocalDate getDate() {
        return date;
    }

    public int getPositiveCount() {
        return positiveCount;
    }

    public int getNegativeCount() {
        return negativeCount;
    }

    public int getNeutralCount() {
        return neutralCount;
    }

    public int getTotal() {
        return positiveCount + negativeCount + neutralCount;
    }
}
