package ec.edu.espe.systemliquorstore.report;

import ec.edu.espe.systemliquorstore.model.Sale;
import java.io.IOException;
import java.nio.file.Path;

@FunctionalInterface
public interface InvoiceRenderer {
    Path generate(Sale sale, String customerName, Path outputDirectory) throws IOException;
}
