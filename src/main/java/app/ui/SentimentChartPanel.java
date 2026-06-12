package app.ui;

import app.model.DailySentimentStat;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

public class SentimentChartPanel extends JPanel {
    private List<DailySentimentStat> stats = new ArrayList<>();
    private final Color positiveColor = new Color(34, 139, 90);
    private final Color negativeColor = new Color(194, 65, 52);
    private final Color neutralColor = new Color(91, 111, 132);

    public SentimentChartPanel() {
        setBackground(Color.WHITE);
    }

    public void setStats(List<DailySentimentStat> stats) {
        this.stats = new ArrayList<>(stats);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int left = 56;
        int right = 28;
        int top = 42;
        int bottom = 58;
        int chartWidth = width - left - right;
        int chartHeight = height - top - bottom;

        g.setColor(new Color(35, 43, 51));
        g.setFont(g.getFont().deriveFont(16f));
        g.drawString("Bien dong cam xuc theo ngay", left, 24);

        if (stats.isEmpty()) {
            g.setColor(neutralColor);
            g.drawString("Khong co du lieu phu hop bo loc", left, top + 24);
            g.dispose();
            return;
        }

        int max = stats.stream()
                .mapToInt(stat -> Math.max(stat.getPositiveCount(), Math.max(stat.getNegativeCount(), stat.getNeutralCount())))
                .max()
                .orElse(1);
        max = Math.max(max, 1);

        drawAxes(g, left, top, chartWidth, chartHeight, max);
        drawSeries(g, left, top, chartWidth, chartHeight, max, Series.POSITIVE);
        drawSeries(g, left, top, chartWidth, chartHeight, max, Series.NEGATIVE);
        drawSeries(g, left, top, chartWidth, chartHeight, max, Series.NEUTRAL);
        drawLegend(g, width - 310, 16);
        drawDates(g, left, top, chartWidth, chartHeight);

        g.dispose();
    }

    private void drawAxes(Graphics2D g, int left, int top, int chartWidth, int chartHeight, int max) {
        g.setColor(new Color(225, 229, 234));
        for (int i = 0; i <= 4; i++) {
            int y = top + chartHeight - (chartHeight * i / 4);
            g.drawLine(left, y, left + chartWidth, y);
            g.setColor(new Color(93, 105, 118));
            g.drawString(String.valueOf(max * i / 4), 18, y + 4);
            g.setColor(new Color(225, 229, 234));
        }
        g.setColor(new Color(93, 105, 118));
        g.drawLine(left, top, left, top + chartHeight);
        g.drawLine(left, top + chartHeight, left + chartWidth, top + chartHeight);
    }

    private void drawSeries(Graphics2D g, int left, int top, int chartWidth, int chartHeight, int max, Series series) {
        g.setColor(series.color(this));
        g.setStroke(new BasicStroke(2.5f));
        int previousX = -1;
        int previousY = -1;

        for (int i = 0; i < stats.size(); i++) {
            int x = pointX(left, chartWidth, i);
            int value = series.value(stats.get(i));
            int y = top + chartHeight - (int) Math.round((value / (double) max) * chartHeight);
            if (previousX >= 0) {
                g.drawLine(previousX, previousY, x, y);
            }
            g.fillOval(x - 4, y - 4, 8, 8);
            previousX = x;
            previousY = y;
        }
    }

    private void drawLegend(Graphics2D g, int x, int y) {
        drawLegendItem(g, x, y, positiveColor, "Tich cuc");
        drawLegendItem(g, x + 96, y, negativeColor, "Tieu cuc");
        drawLegendItem(g, x + 190, y, neutralColor, "Trung lap");
    }

    private void drawLegendItem(Graphics2D g, int x, int y, Color color, String label) {
        g.setColor(color);
        g.fillRoundRect(x, y, 18, 8, 6, 6);
        g.setColor(new Color(35, 43, 51));
        g.drawString(label, x + 24, y + 9);
    }

    private void drawDates(Graphics2D g, int left, int top, int chartWidth, int chartHeight) {
        g.setColor(new Color(93, 105, 118));
        FontMetrics metrics = g.getFontMetrics();
        for (int i = 0; i < stats.size(); i++) {
            String label = stats.get(i).getDate().getMonthValue() + "/" + stats.get(i).getDate().getDayOfMonth();
            int x = pointX(left, chartWidth, i);
            g.drawString(label, x - metrics.stringWidth(label) / 2, top + chartHeight + 24);
        }
    }

    private int pointX(int left, int chartWidth, int index) {
        if (stats.size() == 1) {
            return left + chartWidth / 2;
        }
        return left + (chartWidth * index / (stats.size() - 1));
    }

    private enum Series {
        POSITIVE,
        NEGATIVE,
        NEUTRAL;

        int value(DailySentimentStat stat) {
            return switch (this) {
                case POSITIVE -> stat.getPositiveCount();
                case NEGATIVE -> stat.getNegativeCount();
                case NEUTRAL -> stat.getNeutralCount();
            };
        }

        Color color(SentimentChartPanel panel) {
            return switch (this) {
                case POSITIVE -> panel.positiveColor;
                case NEGATIVE -> panel.negativeColor;
                case NEUTRAL -> panel.neutralColor;
            };
        }
    }
}
