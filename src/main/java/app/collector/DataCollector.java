package app.collector;

import app.config.CollectionRequest;
import app.model.SocialPost;

import java.io.IOException;
import java.util.List;

public interface DataCollector {
    List<SocialPost> collect(CollectionRequest request) throws IOException;
}
