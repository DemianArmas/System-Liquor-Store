package ec.edu.espe.systemliquorstore.report;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Landscape report with repeated column headings and wrapped values. */
public final class PdfReport {
    private static final int WIDTH = 842;
    private static final int HEIGHT = 595;
    private static final int LEFT = 32;
    private static final int TABLE_WIDTH = WIDTH - 2 * LEFT;
    private static final int LINE_HEIGHT = 13;

    private PdfReport() { }

    public static Path export(String directory, String filename, String title, String subtitle,
            List<String[]> rows, int... weights) throws IOException {
        if (directory.isBlank()) {
            throw new IllegalArgumentException("Seleccione una carpeta de destino.");
        }

        List<byte[]> pages = new ArrayList<>();
        int[] columns = widths(weights);
        StringBuilder page = header(title, subtitle, rows.get(0), columns);
        int y = 471;
        for (int row = 1; row < rows.size(); row++) {
            List<List<String>> cells = new ArrayList<>();
            int lines = 1;
            for (int col = 0; col < columns.length; col++) {
                List<String> cell = wrap(rows.get(row)[col], (columns[col] - 12) / 6);
                cells.add(cell);
                lines = Math.max(lines, cell.size());
            }

            int first = 0;
            while (first < lines) {
                int capacity = (y - 43 - 8) / LINE_HEIGHT;
                if (capacity <= 0 || (first == 0 && lines <= 32 && lines > capacity)) {
                    pages.add(finish(page, pages.size() + 1));
                    page = header(title, subtitle, rows.get(0), columns);
                    y = 471;
                    capacity = (y - 43 - 8) / LINE_HEIGHT;
                }
                int count = Math.min(lines - first, capacity);
                int height = count * LINE_HEIGHT + 8;
                if (row % 2 == 1) {
                    fill(page, "0.94 0.96 0.98", LEFT, y - height, TABLE_WIDTH, height);
                }
                int x = LEFT + 6;
                for (int col = 0; col < columns.length; col++) {
                    List<String> cell = cells.get(col);
                    for (int i = 0; i < count && first + i < cell.size(); i++) {
                        text(page, 3, 10, x, y - 14 - LINE_HEIGHT * i, cell.get(first + i));
                    }
                    x += columns[col];
                }
                first += count;
                y -= height;
            }
        }
        if (rows.size() == 1) {
            text(page, 1, 11, LEFT + 6, 449, "No hay registros para este reporte.");
        }
        pages.add(finish(page, pages.size() + 1));
        Path folder = Path.of(directory).toAbsolutePath().normalize();
        Files.createDirectories(folder);
        return Files.write(folder.resolve(filename + ".pdf"), PdfDocument.write(pages, WIDTH, HEIGHT));
    }

    private static int[] widths(int[] weights) {
        int total = 0;
        for (int weight : weights) {
            total += weight;
        }
        int[] columns = new int[weights.length];
        for (int i = 0; i < weights.length; i++) {
            columns[i] = TABLE_WIDTH * weights[i] / total;
        }
        return columns;
    }

    private static List<String> wrap(String value, int width) {
        String remaining = value == null ? "" : value.replaceAll("\\s+", " ").strip();
        List<String> lines = new ArrayList<>();
        while (remaining.length() > width) {
            int split = remaining.lastIndexOf(' ', width);
            if (split <= 0) {
                split = width;
            }
            lines.add(remaining.substring(0, split));
            remaining = remaining.substring(split).stripLeading();
        }
        lines.add(remaining);
        return lines;
    }

    private static StringBuilder header(String title, String subtitle, String[] labels, int[] columns) {
        StringBuilder page = new StringBuilder();
        fill(page, "0.08 0.16 0.23", 0, 500, WIDTH, 95);
        fill(page, "0.04 0.48 0.43", 0, 497, WIDTH, 3);
        page.append("1 1 1 rg\n");
        text(page, 2, 10, LEFT, 567, "LICORERÍA EL GATO");
        text(page, 2, 24, LEFT, 539, title);
        text(page, 1, 10, LEFT, 519, subtitle);
        fill(page, "0.04 0.40 0.36", LEFT, 471, TABLE_WIDTH, 22);
        page.append("1 1 1 rg\n");
        int x = LEFT + 6;
        for (int col = 0; col < labels.length; col++) {
            text(page, 2, 10, x, 479, labels[col]);
            x += columns[col];
        }
        page.append("0.08 0.16 0.23 rg\n");
        return page;
    }

    private static byte[] finish(StringBuilder page, int number) {
        fill(page, "0.80 0.85 0.88", LEFT, 36, TABLE_WIDTH, 1);
        page.append("0.22 0.30 0.37 rg\n");
        text(page, 1, 9, LEFT, 22, "Licorería El Gato");
        text(page, 1, 9, WIDTH - 103, 22, "Página " + number);
        return PdfDocument.ascii(page.toString());
    }

    private static void fill(StringBuilder page, String color, int x, int y, int width, int height) {
        page.append(String.format(Locale.ROOT, "q %s rg %d %d %d %d re f Q%n", color, x, y, width, height));
    }

    private static void text(StringBuilder page, int font, int size, int x, int y, String text) {
        page.append(String.format(Locale.ROOT, "BT /F%d %d Tf %d %d Td (%s) Tj ET%n",
                font, size, x, y, PdfDocument.escapePdf(text)));
    }
}

