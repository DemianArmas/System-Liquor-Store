package ec.edu.espe.systemliquorstore.report;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;

@FunctionalInterface
public interface ReportGenerator {
    Path generate(String directory, String filename, String subtitle, LocalDate start, LocalDate end) throws IOException;
}
