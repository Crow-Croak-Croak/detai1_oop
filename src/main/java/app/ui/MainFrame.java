package app.ui;

import app.analysis.SentimentPipeline;
import app.analysis.TimeSentimentAnalysisTask;
import app.config.CollectionRequest;
import app.model.AnalyzedPost;
import app.model.DailySentimentStat;
import app.model.SentimentLabel;
import app.model.SocialPost;
import app.preprocessing.DefaultTextPreprocessor;
import app.repository.CsvPostRepository;
import app.sentiment.KeywordSentimentAnalyzer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class MainFrame extends JFrame {
    private static final Path DATA_PATH = Path.of("data", "sample_posts.csv");

    private final JTextField keywordField = new JTextField("bao Yagi, cuu tro, thiet hai", 28);
    private final JTextField startDateField = new JTextField("2024-09-06", 10);
    private final JTextField endDateField = new JTextField("2024-09-16", 10);
    private final JCheckBox showAllDataCheckBox = new JCheckBox("Hien tat ca");
    private final DefaultTableModel postTableModel = new DefaultTableModel(
            new Object[]{"ID", "Ngay", "Nguon", "Cam xuc", "Noi dung", "URL"}, 0
    );
    private final DefaultTableModel statTableModel = new DefaultTableModel(
            new Object[]{"Ngay", "Tich cuc", "Tieu cuc", "Trung lap", "Tong"}, 0
    );
    private final SentimentChartPanel chartPanel = new SentimentChartPanel();
    private final JLabel summaryLabel = new JLabel("Chua co du lieu");
    private final CsvPostRepository repository = new CsvPostRepository(DATA_PATH);
    private final JTable postTable = createTable(postTableModel);
    private List<SocialPost> allPosts = new ArrayList<>();

    public MainFrame() {
        super("Humanitarian Logistics Social Sentiment");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        add(createToolbar(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);
        add(createSummary(), BorderLayout.SOUTH);

        loadData();
        runAnalysis();
    }

    private JPanel createToolbar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        showAllDataCheckBox.addActionListener(event -> runAnalysis());
        JButton analyzeButton = new JButton("Phan tich");
        analyzeButton.addActionListener(event -> runAnalysis());
        JButton addButton = new JButton("Them");
        addButton.addActionListener(event -> addPost());
        JButton editButton = new JButton("Sua");
        editButton.addActionListener(event -> editSelectedPost());
        JButton deleteButton = new JButton("Xoa");
        deleteButton.addActionListener(event -> deleteSelectedPost());
        JButton saveButton = new JButton("Luu CSV");
        saveButton.addActionListener(event -> saveData());
        JButton reloadButton = new JButton("Tai lai");
        reloadButton.addActionListener(event -> {
            loadData();
            runAnalysis();
        });

        panel.add(new JLabel("Tu khoa:"));
        panel.add(keywordField);
        panel.add(new JLabel("Tu ngay:"));
        panel.add(startDateField);
        panel.add(new JLabel("Den ngay:"));
        panel.add(endDateField);
        panel.add(showAllDataCheckBox);
        panel.add(analyzeButton);
        panel.add(addButton);
        panel.add(editButton);
        panel.add(deleteButton);
        panel.add(saveButton);
        panel.add(reloadButton);
        return panel;
    }

    private JSplitPane createContent() {
        postTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        postTable.getColumnModel().getColumn(1).setPreferredWidth(90);
        postTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        postTable.getColumnModel().getColumn(3).setPreferredWidth(90);
        postTable.getColumnModel().getColumn(4).setPreferredWidth(560);
        postTable.getColumnModel().getColumn(5).setPreferredWidth(160);

        JTable statTable = createTable(statTableModel);
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        rightPanel.add(chartPanel, BorderLayout.CENTER);
        rightPanel.add(new JScrollPane(statTable), BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(postTable),
                rightPanel
        );
        splitPane.setResizeWeight(0.56);
        return splitPane;
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < Math.min(3, table.getColumnCount()); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        return table;
    }

    private JPanel createSummary() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(6, 12, 10, 12));
        summaryLabel.setFont(summaryLabel.getFont().deriveFont(Font.BOLD));
        panel.add(summaryLabel, BorderLayout.WEST);
        return panel;
    }

    private void runAnalysis() {
        try {
            CollectionRequest request = new CollectionRequest(
                    parseKeywords(keywordField.getText()),
                    LocalDate.parse(startDateField.getText().trim()),
                    LocalDate.parse(endDateField.getText().trim())
            );

            List<SocialPost> posts = filterPosts(request);
            SentimentPipeline pipeline = new SentimentPipeline(
                    new KeywordSentimentAnalyzer(new DefaultTextPreprocessor())
            );
            List<AnalyzedPost> analyzedPosts = pipeline.analyzePosts(posts);
            List<DailySentimentStat> stats = new TimeSentimentAnalysisTask().analyze(analyzedPosts);

            updatePostTable(analyzedPosts);
            updateStatTable(stats);
            chartPanel.setStats(stats);
            updateSummary(analyzedPosts, stats);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi phan tich", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadData() {
        try {
            allPosts = new ArrayList<>(repository.findAll());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi tai du lieu", JOptionPane.ERROR_MESSAGE);
            allPosts = new ArrayList<>();
        }
    }

    private List<SocialPost> filterPosts(CollectionRequest request) {
        if (showAllDataCheckBox.isSelected()) {
            return List.copyOf(allPosts);
        }
        return allPosts.stream()
                .filter(post -> !post.getCreatedAt().toLocalDate().isBefore(request.getStartDate()))
                .filter(post -> !post.getCreatedAt().toLocalDate().isAfter(request.getEndDate()))
                .filter(post -> matchesKeyword(post, request.getKeywords()))
                .toList();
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

    private List<String> parseKeywords(String text) {
        return Arrays.stream(text.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .toList();
    }

    private void updatePostTable(List<AnalyzedPost> posts) {
        postTableModel.setRowCount(0);
        for (AnalyzedPost analyzedPost : posts) {
            postTableModel.addRow(new Object[]{
                    analyzedPost.getPost().getId(),
                    analyzedPost.getPost().getCreatedAt().toLocalDate(),
                    analyzedPost.getPost().getSource(),
                    analyzedPost.getSentiment().getLabel().getDisplayName(),
                    analyzedPost.getPost().getContent(),
                    analyzedPost.getPost().getUrl()
            });
        }
    }

    private void updateStatTable(List<DailySentimentStat> stats) {
        statTableModel.setRowCount(0);
        for (DailySentimentStat stat : stats) {
            statTableModel.addRow(new Object[]{
                    stat.getDate(),
                    stat.getPositiveCount(),
                    stat.getNegativeCount(),
                    stat.getNeutralCount(),
                    stat.getTotal()
            });
        }
    }

    private void updateSummary(List<AnalyzedPost> posts, List<DailySentimentStat> stats) {
        long positive = posts.stream().filter(post -> post.getSentiment().getLabel() == SentimentLabel.POSITIVE).count();
        long negative = posts.stream().filter(post -> post.getSentiment().getLabel() == SentimentLabel.NEGATIVE).count();
        long neutral = posts.stream().filter(post -> post.getSentiment().getLabel() == SentimentLabel.NEUTRAL).count();

        DailySentimentStat peakNegative = stats.stream()
                .max((a, b) -> Integer.compare(a.getNegativeCount(), b.getNegativeCount()))
                .orElse(null);

        String peakText = peakNegative == null
                ? "khong co ngay cao diem"
                : "dinh tieu cuc: " + peakNegative.getDate() + " (" + peakNegative.getNegativeCount() + ")";
        summaryLabel.setText("Tong: " + posts.size()
                + " | Tich cuc: " + positive
                + " | Tieu cuc: " + negative
                + " | Trung lap: " + neutral
                + " | " + peakText);
    }

    private void addPost() {
        Optional<SocialPost> result = PostDialog.showDialog(this, null, nextId(), defaultInputDate());
        result.ifPresent(post -> {
            allPosts.add(post);
            showAllDataCheckBox.setSelected(true);
            runAnalysis();
            selectPost(post.getId());
        });
    }

    private void editSelectedPost() {
        SocialPost selectedPost = getSelectedPost();
        if (selectedPost == null) {
            JOptionPane.showMessageDialog(this, "Hay chon mot dong de sua.", "Chua chon du lieu", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Optional<SocialPost> result = PostDialog.showDialog(this, selectedPost, selectedPost.getId(), selectedPost.getCreatedAt().toLocalDate());
        result.ifPresent(updatedPost -> {
            for (int i = 0; i < allPosts.size(); i++) {
                if (allPosts.get(i).getId().equals(selectedPost.getId())) {
                    allPosts.set(i, updatedPost);
                    break;
                }
            }
            runAnalysis();
            selectPost(updatedPost.getId());
        });
    }

    private void deleteSelectedPost() {
        SocialPost selectedPost = getSelectedPost();
        if (selectedPost == null) {
            JOptionPane.showMessageDialog(this, "Hay chon mot dong de xoa.", "Chua chon du lieu", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Xoa bai viet ID " + selectedPost.getId() + "?",
                "Xac nhan xoa",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            allPosts.removeIf(post -> post.getId().equals(selectedPost.getId()));
            runAnalysis();
        }
    }

    private void saveData() {
        try {
            repository.saveAll(allPosts);
            JOptionPane.showMessageDialog(this, "Da luu du lieu vao " + DATA_PATH, "Da luu", JOptionPane.INFORMATION_MESSAGE);
            runAnalysis();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Loi luu du lieu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private SocialPost getSelectedPost() {
        int selectedRow = postTable.getSelectedRow();
        if (selectedRow < 0) {
            return null;
        }
        String id = String.valueOf(postTableModel.getValueAt(selectedRow, 0));
        return allPosts.stream()
                .filter(post -> post.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    private String nextId() {
        int maxId = allPosts.stream()
                .map(SocialPost::getId)
                .filter(id -> id.matches("\\d+"))
                .map(Integer::parseInt)
                .max(Comparator.naturalOrder())
                .orElse(0);
        return String.valueOf(maxId + 1);
    }

    private LocalDate defaultInputDate() {
        try {
            return LocalDate.parse(endDateField.getText().trim());
        } catch (RuntimeException ex) {
            return LocalDate.now();
        }
    }

    private void selectPost(String id) {
        for (int row = 0; row < postTableModel.getRowCount(); row++) {
            if (String.valueOf(postTableModel.getValueAt(row, 0)).equals(id)) {
                postTable.setRowSelectionInterval(row, row);
                postTable.scrollRectToVisible(postTable.getCellRect(row, 0, true));
                return;
            }
        }
    }

    private static class PostDialog extends JDialog {
        private final JTextField idField = new JTextField(16);
        private final JTextField sourceField = new JTextField(24);
        private final JTextField dateField = new JTextField(16);
        private final JTextField urlField = new JTextField(30);
        private final JTextArea contentArea = new JTextArea(5, 34);
        private SocialPost result;

        private PostDialog(JFrame owner, SocialPost post, String defaultId, LocalDate defaultDate) {
            super(owner, post == null ? "Them bai viet" : "Sua bai viet", true);
            setLayout(new BorderLayout(8, 8));
            setMinimumSize(new Dimension(520, 360));

            idField.setText(post == null ? defaultId : post.getId());
            idField.setEditable(false);
            sourceField.setText(post == null ? "Facebook" : post.getSource());
            dateField.setText(post == null ? defaultDate.toString() : post.getCreatedAt().toLocalDate().toString());
            urlField.setText(post == null ? "" : post.getUrl());
            contentArea.setLineWrap(true);
            contentArea.setWrapStyleWord(true);
            contentArea.setText(post == null ? "" : post.getContent());

            add(createForm(), BorderLayout.CENTER);
            add(createActions(), BorderLayout.SOUTH);
            pack();
            setLocationRelativeTo(owner);
        }

        static Optional<SocialPost> showDialog(JFrame owner, SocialPost post, String defaultId, LocalDate defaultDate) {
            PostDialog dialog = new PostDialog(owner, post, defaultId, defaultDate);
            dialog.setVisible(true);
            return Optional.ofNullable(dialog.result);
        }

        private JPanel createForm() {
            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.anchor = GridBagConstraints.WEST;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            addRow(panel, gbc, 0, "ID:", idField);
            addRow(panel, gbc, 1, "Nguon:", sourceField);
            addRow(panel, gbc, 2, "Ngay:", dateField);
            addRow(panel, gbc, 3, "URL:", urlField);

            gbc.gridx = 0;
            gbc.gridy = 4;
            gbc.weightx = 0;
            gbc.weighty = 1;
            gbc.fill = GridBagConstraints.NORTH;
            panel.add(new JLabel("Noi dung:"), gbc);

            gbc.gridx = 1;
            gbc.weightx = 1;
            gbc.fill = GridBagConstraints.BOTH;
            panel.add(new JScrollPane(contentArea), gbc);
            return panel;
        }

        private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.weightx = 0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            panel.add(new JLabel(label), gbc);

            gbc.gridx = 1;
            gbc.weightx = 1;
            panel.add(field, gbc);
        }

        private JPanel createActions() {
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
            JButton cancelButton = new JButton("Huy");
            cancelButton.addActionListener(event -> dispose());
            JButton saveButton = new JButton("Dong y");
            saveButton.addActionListener(event -> submit());
            panel.add(cancelButton);
            panel.add(saveButton);
            return panel;
        }

        private void submit() {
            try {
                String id = idField.getText().trim();
                String source = sourceField.getText().trim();
                LocalDate date = LocalDate.parse(dateField.getText().trim());
                String content = contentArea.getText().trim();
                String url = urlField.getText().trim();

                if (source.isBlank() || content.isBlank()) {
                    JOptionPane.showMessageDialog(this, "Nguon va noi dung khong duoc de trong.", "Du lieu khong hop le", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                result = new SocialPost(id, source, date.atStartOfDay(), content, url);
                dispose();
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, "Ngay phai co dinh dang yyyy-MM-dd.", "Du lieu khong hop le", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
