package app.model;

public class AnalyzedPost {
    private final SocialPost post;
    private final SentimentResult sentiment;

    public AnalyzedPost(SocialPost post, SentimentResult sentiment) {
        this.post = post;
        this.sentiment = sentiment;
    }

    public SocialPost getPost() {
        return post;
    }

    public SentimentResult getSentiment() {
        return sentiment;
    }
}
