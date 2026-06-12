package app.repository;

import app.model.SocialPost;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CsvPostRepository {
    private final Path csvPath;

    public CsvPostRepository(Path csvPath) {
        this.csvPath = csvPath;
    }

    public List<SocialPost> findAll() throws IOException {
        List<SocialPost> posts = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                List<String> columns = parseCsvLine(line);
                if (columns.size() < 5) {
                    continue;
                }
                LocalDateTime createdAt = LocalDate.parse(columns.get(2)).atStartOfDay();
                posts.add(new SocialPost(columns.get(0), columns.get(1), createdAt, columns.get(3), columns.get(4)));
            }
        }
        return posts;
    }

    public void saveAll(List<SocialPost> posts) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("id,source,createdAt,content,url");
        for (SocialPost post : posts) {
            lines.add(String.join(",",
                    escapeCsv(post.getId()),
                    escapeCsv(post.getSource()),
                    escapeCsv(post.getCreatedAt().toLocalDate().toString()),
                    escapeCsv(post.getContent()),
                    escapeCsv(post.getUrl())
            ));
        }
        Files.write(csvPath, lines, StandardCharsets.UTF_8);
    }

    private List<String> parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                quoted = !quoted;
            } else if (c == ',' && !quoted) {
                values.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        values.add(current.toString().trim());
        return values;
    }

    private String escapeCsv(String value) {
        String text = value == null ? "" : value;
        boolean mustQuote = text.contains(",") || text.contains("\"") || text.contains("\n") || text.contains("\r");
        text = text.replace("\"", "\"\"");
        return mustQuote ? "\"" + text + "\"" : text;
    }
}
