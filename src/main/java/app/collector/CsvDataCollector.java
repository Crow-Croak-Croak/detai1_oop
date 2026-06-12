package app.collector;

import app.config.CollectionRequest;
import app.model.SocialPost;
import app.repository.CsvPostRepository;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class CsvDataCollector implements DataCollector {
    private final CsvPostRepository repository;

    public CsvDataCollector(Path csvPath) {
        this.repository = new CsvPostRepository(csvPath);
    }

    @Override
    public List<SocialPost> collect(CollectionRequest request) throws IOException {
        return repository.findAll().stream()
                .filter(post -> isInRange(post.getCreatedAt().toLocalDate(), request))
                .filter(post -> matchesKeyword(post, request.getKeywords()))
                .toList();
    }

    private boolean isInRange(LocalDate date, CollectionRequest request) {
        return !date.isBefore(request.getStartDate()) && !date.isAfter(request.getEndDate());
    }

    private boolean matchesKeyword(SocialPost post, List<String> keywords) {
        if (keywords.isEmpty()) {
            return true;
        }
        String content = post.getContent().toLowerCase();
        return keywords.stream()
                .map(String::toLowerCase)
                .anyMatch(content::contains);
    }
}
