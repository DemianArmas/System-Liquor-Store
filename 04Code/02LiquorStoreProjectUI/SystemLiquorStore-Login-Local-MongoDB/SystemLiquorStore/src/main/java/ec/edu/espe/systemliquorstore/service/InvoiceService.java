package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.report.InvoiceRenderer;
import java.io.IOException;
import java.nio.file.Path;

public final class InvoiceService {
    private static final double AUTOMATIC_INVOICE_MINIMUM = 50.00;
    private final InvoiceRenderer renderer;
    private final Path directory;

    public InvoiceService(InvoiceRenderer renderer, Path directory) {
        this.renderer = renderer;
        this.directory = directory;
    }

    public boolean requiresInvoice(Sale sale) {
        return sale.isCompleted() && sale.getTotalAmount() >= AUTOMATIC_INVOICE_MINIMUM;
    }

    public Path generate(Sale sale, String customerName) throws IOException {
        if (sale == null || !sale.isCompleted() || !sale.isValid()) {
            throw new IllegalArgumentException("Only completed sales can be invoiced.");
        }
        return renderer.generate(sale, customerName, directory);
    }
}
