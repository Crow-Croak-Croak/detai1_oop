package app.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class SocialPost {
    private final String id;
    private final String source;
    private final LocalDateTime createdAt;
    private final String content;
    private final String url;

    public SocialPost(String id, String source, LocalDateTime createdAt, String content, String url) {
        this.id = Objects.requireNonNull(id);
        this.source = Objects.requireNonNull(source);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.content = Objects.requireNonNull(content);
        this.url = url == null ? "" : url;
    }

    public String getId() {
        return id;
    }

    public String getSource() {
        return source;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getContent() {
        return content;
    }

    public String getUrl() {
        return url;
    }
}
