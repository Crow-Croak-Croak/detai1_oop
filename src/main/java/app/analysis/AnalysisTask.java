package app.analysis;

import app.model.AnalyzedPost;
import app.model.SocialPost;

import java.util.List;

public interface AnalysisTask<R> {
    R analyze(List<AnalyzedPost> posts);

    default String getName() {
        return getClass().getSimpleName();
    }
}
