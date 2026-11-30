import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

/**
 * Wykres słupkowy rysowany w technologii Java2D (bez dodatkowych bibliotek).
 * Każda seria danych to mapa: liczba wątków -> czas wykonania w milisekundach.
 */
public class Chart extends JPanel {

    private static final Color[] SERIES_COLORS = {
            new Color(58, 134, 255),   // niebieski - wątki platformowe
            new Color(255, 159, 67),   // pomarańczowy - wątki wirtualne
            new Color(46, 196, 182),
            new Color(214, 93, 177)
    };

    private static final int PREFERRED_WIDTH = 960;
    private static final int PREFERRED_HEIGHT = 540;
    private static final int PADDING_LEFT = 70;
    private static final int PADDING_RIGHT = 24;
    private static final int PADDING_TOP = 68;
    private static final int PADDING_BOTTOM = 58;
    private static final int TICK_COUNT = 5;

    private static final Color TEXT_COLOR = new Color(35, 35, 35);
    private static final Color AXIS_TEXT_COLOR = new Color(90, 90, 90);
    private static final Color GRID_COLOR = new Color(226, 226, 226);
    private static final Color AXIS_COLOR = new Color(70, 70, 70);

    private final String title;
    private final List<String> seriesNames = new ArrayList<>();
    private final List<Map<Integer, Long>> seriesData = new ArrayList<>();

    public Chart(String title) {
        this.title = (title == null) ? "" : title;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(PREFERRED_WIDTH, PREFERRED_HEIGHT));
    }

    /**
     * Dodaje serię danych do wykresu.
     *
     * @param name                nazwa serii (wyświetlana w legendzie)
     * @param valuesInMilliSeconds mapa: oś X (np. liczba wątków) -> czas w ms
     */
    public void addSeries(String name, Map<Integer, Long> valuesInMilliSeconds) {
        if (name == null || valuesInMilliSeconds == null) {
            throw new IllegalArgumentException("Nazwa serii i dane nie mogą być null.");
        }
        seriesNames.add(name);
        seriesData.add(valuesInMilliSeconds);
    }

    /** Otwiera okno z wykresem. */
    public void showChart() {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame(title);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(this);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    /**
     * Zapisuje wykres do pliku JPG.
     * Jeśli panel nie jest jeszcze wyświetlony, rysuje go w rozmiarze preferowanym.
     *
     * @param path ścieżka pliku wyjściowego, np. "chart_t10.jpg"
     * @throws IOException gdy nie udało się zapisać pliku
     */
    public void saveToFile(String path) throws IOException {
        int width = getWidth() > 0 ? getWidth() : PREFERRED_WIDTH;
        int height = getHeight() > 0 ? getHeight() : PREFERRED_HEIGHT;

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(getBackground() != null ? getBackground() : Color.WHITE);
            g2.fillRect(0, 0, width, height);
            drawChart(g2, width, height);
        } finally {
            g2.dispose();
        }

        File file = new File(path);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Nie udało się utworzyć katalogu: " + parent);
        }
        if (!ImageIO.write(image, "jpg", file)) {
            throw new IOException("Brak zapisu JPEG dla ścieżki: " + path);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        try {
            drawChart(g2);
        } finally {
            g2.dispose();
        }
    }

    private void drawChart(Graphics2D g2) {
        drawChart(g2, getWidth(), getHeight());
    }

    private void drawChart(Graphics2D g2, int width, int height) {

        Font titleFont = new Font(Font.SANS_SERIF, Font.BOLD, 17);
        Font labelFont = new Font(Font.SANS_SERIF, Font.PLAIN, 12);

        if (seriesData.isEmpty() || seriesNames.size() != seriesData.size()) {
            drawCentered(g2, "Brak danych do wyświetlenia", width / 2, height / 2, labelFont, AXIS_TEXT_COLOR);
            return;
        }

        // oś X - posortowany zbiór kluczy ze wszystkich serii (np. liczby wątków 1..10)
        List<Integer> categories = new ArrayList<>();
        for (Map<Integer, Long> data : seriesData) {
            categories.addAll(data.keySet());
        }
        categories = new ArrayList<>(new TreeSet<>(categories));

        if (categories.isEmpty()) {
            drawCentered(g2, "Brak danych do wyświetlenia", width / 2, height / 2, labelFont, AXIS_TEXT_COLOR);
            return;
        }

        double maxValueSeconds = 0;
        for (Map<Integer, Long> data : seriesData) {
            for (Long value : data.values()) {
                if (value != null) {
                    maxValueSeconds = Math.max(maxValueSeconds, value / 1000.0);
                }
            }
        }
        double maxY = niceCeiling(maxValueSeconds);
        if (maxY <= 0) {
            maxY = 1;
        }

        // tytuł
        g2.setColor(TEXT_COLOR);
        g2.setFont(titleFont);
        drawCentered(g2, title, width / 2, 26, titleFont, TEXT_COLOR);

        // legenda pod tytułem
        int legendY = 50;
        drawLegend(g2, width, legendY, labelFont);

        // obszar wykresu
        int plotX = PADDING_LEFT;
        int plotY = PADDING_TOP;
        int plotWidth = Math.max(1, width - PADDING_LEFT - PADDING_RIGHT);
        int plotHeight = Math.max(1, height - PADDING_TOP - PADDING_BOTTOM);

        // poziome linie siatki + etykiety osi Y
        g2.setFont(labelFont);
        FontMetrics labelFm = g2.getFontMetrics();
        for (int i = 0; i <= TICK_COUNT; i++) {
            double value = maxY * i / TICK_COUNT;
            int y = plotY + plotHeight - (int) Math.round(plotHeight * i / (double) TICK_COUNT);

            g2.setColor(i == 0 ? AXIS_COLOR : GRID_COLOR);
            g2.drawLine(plotX, y, plotX + plotWidth, y);

            String text = formatTick(value);
            g2.setColor(AXIS_TEXT_COLOR);
            g2.drawString(text, plotX - labelFm.stringWidth(text) - 8, y + labelFm.getAscent() / 2 - 1);
        }

        // pionowa linia osi Y
        g2.setColor(AXIS_COLOR);
        g2.drawLine(plotX, plotY, plotX, plotY + plotHeight);

        // tytuł osi Y (obrócony o 90 stopni)
        drawRotatedAxisTitle(g2, "Czas [s]", plotX - 48, plotY + plotHeight / 2, labelFont);

        // słupki
        int seriesCount = seriesData.size();
        double groupWidth = plotWidth / (double) categories.size();
        double innerWidth = groupWidth * 0.74;
        double gap = Math.min(6, groupWidth * 0.06);
        double barWidth = Math.max(4, (innerWidth - gap * (seriesCount - 1)) / seriesCount);

        for (int c = 0; c < categories.size(); c++) {
            int category = categories.get(c);
            double groupCenter = plotX + groupWidth * (c + 0.5);
            double startX = groupCenter - (barWidth * seriesCount + gap * (seriesCount - 1)) / 2;

            for (int s = 0; s < seriesCount; s++) {
                Long millis = seriesData.get(s).get(category);
                if (millis == null) {
                    continue;
                }
                double seconds = millis / 1000.0;
                int barHeight = (int) Math.round(seconds / maxY * plotHeight);
                if (seconds > 0 && barHeight < 1) {
                    barHeight = 1;
                }

                int x = (int) Math.round(startX + s * (barWidth + gap));
                int y = plotY + plotHeight - barHeight;

                g2.setColor(SERIES_COLORS[s % SERIES_COLORS.length]);
                g2.fillRect(x, y, (int) Math.round(barWidth), barHeight);
            }

            // etykieta kategorii pod słupkami
            g2.setFont(labelFont);
            g2.setColor(AXIS_TEXT_COLOR);
            String categoryText = String.valueOf(category);
            FontMetrics categoryFm = g2.getFontMetrics();
            drawCentered(g2, categoryText,
                    (int) Math.round(groupCenter),
                    plotY + plotHeight + 16 + categoryFm.getAscent(),
                    labelFont, AXIS_TEXT_COLOR);
        }

        // tytuł osi X
        drawCentered(g2, "Liczba wątków",
                plotX + plotWidth / 2,
                height - 16,
                labelFont, AXIS_TEXT_COLOR);
    }

    private void drawLegend(Graphics2D g2, int width, int y, Font font) {
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        int swatch = 12;
        int swatchGap = 7;
        int itemGap = 26;

        int legendWidth = 0;
        for (String name : seriesNames) {
            legendWidth += swatch + swatchGap + fm.stringWidth(name) + itemGap;
        }
        legendWidth -= itemGap;

        int x = (width - legendWidth) / 2;
        int swatchY = y - fm.getAscent() + 2;

        for (int i = 0; i < seriesNames.size(); i++) {
            g2.setColor(SERIES_COLORS[i % SERIES_COLORS.length]);
            g2.fillRect(x, swatchY, swatch, swatch);

            String name = seriesNames.get(i);
            g2.setColor(TEXT_COLOR);
            g2.drawString(name, x + swatch + swatchGap, y);

            x += swatch + swatchGap + fm.stringWidth(name) + itemGap;
        }
    }

    private void drawRotatedAxisTitle(Graphics2D g2, String text, int x, int y, Font font) {
        Graphics2D rotated = (Graphics2D) g2.create();
        try {
            rotated.rotate(-Math.PI / 2);
            rotated.translate(-y, x);
            FontMetrics fm = rotated.getFontMetrics();
            rotated.setFont(font);
            rotated.setColor(AXIS_TEXT_COLOR);
            rotated.drawString(text, -fm.stringWidth(text) / 2, fm.getAscent());
        } finally {
            rotated.dispose();
        }
    }

    private void drawCentered(Graphics2D g2, String text, int centerX, int baselineY, Font font, Color color) {
        Font previous = g2.getFont();
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(color);
        g2.drawString(text, centerX - fm.stringWidth(text) / 2, baselineY);
        g2.setFont(previous);
    }

    /** Dobiera „ładną" wartość maksymalną osi Y (np. 0.3 zamiast 0.287). */
    private static double niceCeiling(double value) {
        if (value <= 0) {
            return 1;
        }
        double exponent = Math.floor(Math.log10(value));
        double base = Math.pow(10, exponent);
        double fraction = value / base;
        double niceFraction;
        if (fraction <= 1) {
            niceFraction = 1;
        } else if (fraction <= 2) {
            niceFraction = 2;
        } else if (fraction <= 2.5) {
            niceFraction = 2.5;
        } else if (fraction <= 5) {
            niceFraction = 5;
        } else {
            niceFraction = 10;
        }
        return niceFraction * base;
    }

    /** Zwięzła etykieta dla znaczków osi Y. */
    private static String formatTick(double seconds) {
        Locale locale = Locale.forLanguageTag("pl-PL");
        if (seconds == 0) {
            return "0";
        }
        if (seconds >= 10) {
            return String.format(locale, "%.0f", seconds);
        }
        if (seconds >= 1) {
            return String.format(locale, "%.1f", seconds);
        }
        return String.format(locale, "%.2f", seconds);
    }

    /** Dokładna wartość czasu w sekundach (współdzielona z tabelą w pliku .doc). */
    static String formatSeconds(double seconds) {
        Locale locale = Locale.forLanguageTag("pl-PL");
        if (seconds == 0) {
            return "0";
        }
        if (seconds >= 1) {
            return String.format(locale, "%.1f", seconds);
        }
        return String.format(locale, "%.3f", seconds);
    }
}
