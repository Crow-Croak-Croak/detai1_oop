package app.analysis;

import app.model.AnalyzedPost;
import app.model.SocialPost;
import app.sentiment.SentimentAnalyzer;

import java.util.List;

public class SentimentPipeline {
    private final SentimentAnalyzer sentimentAnalyzer;

    public SentimentPipeline(SentimentAnalyzer sentimentAnalyzer) {
        this.sentimentAnalyzer = sentimentAnalyzer;
    }

    public List<AnalyzedPost> analyzePosts(List<SocialPost> posts) {
        return posts.stream()
                .map(post -> new AnalyzedPost(post, sentimentAnalyzer.analyze(post.getContent())))
                .toList();
    }
}
