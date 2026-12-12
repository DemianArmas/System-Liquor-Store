package ec.edu.espe.systemliquorstore.report;

import ec.edu.espe.systemliquorstore.model.StoreData;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;

public class CsvReport {
    private final Path directory;

    public CsvReport(String directory) {
        this.directory = Paths.get(directory).toAbsolutePath().normalize();
    }

    public Path exportInventory(StoreData data) throws IOException {
        return export("inventory.csv", ReportRows.inventory(data));
    }

    public Path exportSales(StoreData data, LocalDate start, LocalDate end) throws IOException {
        if (!Validation.isValidDate(start) || !Validation.isValidDate(end) || start.compareTo(end) > 0) {
            throw new IllegalArgumentException("Revise las fechas del reporte.");
        }
        return export("sales.csv", ReportRows.sales(data, start, end));
    }

    public Path exportCustomerBalances(StoreData data) throws IOException {
        return export("customer_balances.csv", ReportRows.customerBalances(data));
    }

    private Path export(String filename, List<String[]> rows) throws IOException {
        Files.createDirectories(directory);
        Path file = directory.resolve(filename);
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write('\uFEFF');
            for (String[] row : rows) {
                writeRow(writer, row);
            }
        }
        return file;
    }

    private void writeRow(BufferedWriter writer, String... values) throws IOException {
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                writer.write(",");
            }
            writer.write("\"" + values[i].replace("\"", "\"\"") + "\"");
        }
        writer.newLine();
    }
}


