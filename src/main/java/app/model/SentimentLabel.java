package app.model;

public enum SentimentLabel {
    POSITIVE("Tich cuc"),
    NEGATIVE("Tieu cuc"),
    NEUTRAL("Trung lap");

    private final String displayName;

    SentimentLabel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
