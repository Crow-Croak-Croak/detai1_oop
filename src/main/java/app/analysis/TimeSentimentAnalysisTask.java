package app.analysis;

import app.model.AnalyzedPost;
import app.model.DailySentimentStat;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class TimeSentimentAnalysisTask implements AnalysisTask<List<DailySentimentStat>> {
    @Override
    public List<DailySentimentStat> analyze(List<AnalyzedPost> posts) {
        Map<LocalDate, DailySentimentStat> stats = new TreeMap<>();
        for (AnalyzedPost analyzedPost : posts) {
            LocalDate date = analyzedPost.getPost().getCreatedAt().toLocalDate();
            stats.computeIfAbsent(date, DailySentimentStat::new)
                    .add(analyzedPost.getSentiment().getLabel());
        }
        return List.copyOf(stats.values());
    }
}
