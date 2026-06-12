package app.config;

import java.time.LocalDate;
import java.util.List;

public class CollectionRequest {
    private final List<String> keywords;
    private final LocalDate startDate;
    private final LocalDate endDate;

    public CollectionRequest(List<String> keywords, LocalDate startDate, LocalDate endDate) {
        this.keywords = List.copyOf(keywords);
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }
}
