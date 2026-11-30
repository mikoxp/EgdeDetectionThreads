package presentation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Saves results to a .doc file containing a values table.
 * The file has a .doc extension but holds RTF content, which Word
 * (and LibreOffice) open without any format mismatch warnings.
 */
public class ValuesDoc {

    private static final int CELL_MARGIN_TWIPS = 108;
    private static final int FIRST_COLUMN_WIDTH = 1900;

    private final String title;
    private final List<String> seriesNames = new ArrayList<>();
    private final List<Map<Integer, Long>> seriesData = new ArrayList<>();

    public ValuesDoc(String title) {
        this.title = (title == null) ? "" : title;
    }

    /**
     * @param name                series name (column header)
     * @param valuesInMilliSeconds map: number of threads -> time in ms
     */
    public void addSeries(String name, Map<Integer, Long> valuesInMilliSeconds) {
        if (name == null || valuesInMilliSeconds == null) {
            throw new IllegalArgumentException("Series name and data must not be null.");
        }
        seriesNames.add(name);
        seriesData.add(valuesInMilliSeconds);
    }

    /**
     * Writes the table to a file.
     *
     * @param path file path, e.g. "chart_t10.doc"
     * @throws IOException if the file could not be saved
     */
    public void saveToFile(String path) throws IOException {
        if (seriesData.isEmpty() || seriesNames.size() != seriesData.size()) {
            throw new IllegalStateException("No data series to save.");
        }

        // X axis - sorted set of keys from all series
        List<Integer> categories = new ArrayList<>();
        for (Map<Integer, Long> data : seriesData) {
            categories.addAll(data.keySet());
        }
        categories = new ArrayList<>(new TreeSet<>(categories));

        StringBuilder rtf = new StringBuilder(4096);
        rtf.append("{\\rtf1\\ansi\\ansicpg1252\\deff0");
        rtf.append("{\\fonttbl{\\f0\\fswiss\\fcharset0 Calibri;}}");
        rtf.append("\\viewkind4\\uc1\\pard\\f0\\fs22\n");

        // title and unit note
        rtf.append("\\pard\\qc\\sa120\\b\\fs28 ").append(escape(title)).append("\\b0\\fs22\\par\n");
        rtf.append("\\pard\\qc\\sa200\\i ").append(escape("Time values are given in seconds.")).append("\\i0\\par\n");

        if (categories.isEmpty()) {
            rtf.append("\\pard\\qc ").append(escape("No data to display.")).append("\\par\n");
        } else {
            appendTable(rtf, categories);
        }

        rtf.append("}\n");

        Path file = Paths.get(path);
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
        Files.write(file, rtf.toString().getBytes(StandardCharsets.US_ASCII));
    }

    private void appendTable(StringBuilder rtf, List<Integer> categories) {
        int seriesCount = seriesData.size();
        int dataColumnWidth = (9360 - FIRST_COLUMN_WIDTH) / seriesCount;

        // header row
        rtf.append("\\trowd\\trgaph").append(CELL_MARGIN_TWIPS).append("\\trleft-").append(CELL_MARGIN_TWIPS).append('\n');
        appendCellBorders(rtf, FIRST_COLUMN_WIDTH);
        for (int s = 0; s < seriesCount; s++) {
            appendCellBorders(rtf, FIRST_COLUMN_WIDTH + dataColumnWidth * (s + 1));
        }
        rtf.append("\\pard\\intbl\\qc\\b ").append(escape("Number of threads")).append("\\b0\\cell");
        for (String name : seriesNames) {
            rtf.append("\\pard\\intbl\\qc\\b ").append(escape(name)).append("\\b0\\cell");
        }
        rtf.append("\\row\n");

        // data rows
        for (Integer category : categories) {
            rtf.append("\\trowd\\trgaph").append(CELL_MARGIN_TWIPS).append("\\trleft-").append(CELL_MARGIN_TWIPS).append('\n');
            appendCellBorders(rtf, FIRST_COLUMN_WIDTH);
            for (int s = 0; s < seriesCount; s++) {
                appendCellBorders(rtf, FIRST_COLUMN_WIDTH + dataColumnWidth * (s + 1));
            }

            rtf.append("\\pard\\intbl\\qc ").append(category).append("\\cell");
            for (Map<Integer, Long> data : seriesData) {
                Long millis = data.get(category);
                String value = (millis == null) ? "-" : Chart.formatSeconds(millis / 1000.0);
                rtf.append("\\pard\\intbl\\qc ").append(escape(value)).append("\\cell");
            }
            rtf.append("\\row\n");
        }

        rtf.append("\\pard\\par\n");
    }

    /** Adds borders (15 twips thick) around the cell ending at position cellX. */
    private static void appendCellBorders(StringBuilder rtf, int cellX) {
        rtf.append("\\clbrdrt\\brdrs\\brdrw15");
        rtf.append("\\clbrdrl\\brdrs\\brdrw15");
        rtf.append("\\clbrdrb\\brdrs\\brdrw15");
        rtf.append("\\clbrdrr\\brdrs\\brdrw15");
        rtf.append("\\cellx").append(cellX).append('\n');
    }

    /** Writes text as ASCII, anything outside the range as \\uNNNN? (safe for RTF). */
    private static String escape(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\' || c == '{' || c == '}') {
                sb.append('\\').append(c);
            } else if (c < 128) {
                sb.append(c);
            } else {
                int code = c;
                if (code > 32767) {
                    code -= 65536;
                }
                sb.append("\\u").append(code).append('?');
            }
        }
        return sb.toString();
    }
}
