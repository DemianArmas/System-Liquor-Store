package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.SaleItem;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import ec.edu.espe.systemliquorstore.report.PdfDocument;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Creates a compact one-page-or-more PDF invoice using the standard PDF fonts. */
public final class InvoiceService {


    public Path generate(Sale sale, String customerName, Path outputDirectory) throws IOException {
        if (sale == null || !sale.isCompleted() || !sale.isValid()) {
            throw new IllegalArgumentException("Solo se puede emitir factura para una venta completada.");
        }
        Files.createDirectories(outputDirectory);
        String safeDate = sale.getDate().replaceAll("[^0-9-]", "");
        Path target = outputDirectory.resolve("Factura_Venta_" + sale.getSaleId() + "_" + safeDate + ".pdf");
        List<PdfLine> lines = invoiceLines(sale, customerName);
        Files.write(target, createPdf(lines));
        return target;
    }

    private List<PdfLine> invoiceLines(Sale sale, String customerName) {
        List<PdfLine> lines = new ArrayList<>();
        lines.add(new PdfLine("LICORERÍA EL GATO", true, 18));
        lines.add(new PdfLine("FACTURA DE VENTA", true, 14));
        lines.add(new PdfLine("Factura N°: " + sale.getSaleId() + "                 Fecha: " + sale.getDate(), false, 10));
        lines.add(new PdfLine("Cliente: " + (customerName == null || customerName.isBlank() ? "Consumidor Final" : customerName), false, 10));
        lines.add(new PdfLine("Vendedor: " + sale.getSeller() + "                 Forma de pago: " + sale.getPaymentType(), false, 10));
        lines.add(new PdfLine("Verificación de edad: " + (sale.isAgeVerified() ? "Sí" : "No"), false, 10));
        lines.add(new PdfLine("", false, 10));
        lines.add(new PdfLine(String.format(Locale.US, "%-24s %6s %10s %10s", "Producto", "Cant.", "P. unit.", "Importe"), true, 10));
        lines.add(new PdfLine("--------------------------------------------------------------------------", false, 10));
        for (SaleItem item : sale.getItems()) {
            String productName = item.getProductName();
            if (productName.length() > 24) productName = productName.substring(0, 21) + "...";
            lines.add(new PdfLine(String.format(Locale.US, "%-24s %6d %10.2f %10.2f",
                    productName, item.getQuantity(), item.getUnitSellingPrice(), item.calculateSubtotal()), false, 10));
        }
        lines.add(new PdfLine("", false, 10));
        lines.add(new PdfLine(String.format(Locale.US, "Subtotal: USD %.2f", sale.getSubtotal()), false, 10));
        lines.add(new PdfLine(String.format(Locale.US, "Descuento (%.2f%%): USD %.2f",
                sale.getDiscountPercentage(), sale.getDiscountAmount()), false, 10));
        lines.add(new PdfLine(String.format(Locale.US, "TOTAL: USD %.2f", sale.getTotalAmount()), true, 14));
        lines.add(new PdfLine(String.format(Locale.US, "Ganancia bruta referencial: USD %.2f", sale.calculateGrossProfit()), false, 9));
        lines.add(new PdfLine("Documento generado por el sistema de ventas.", false, 9));
        return lines;
    }

    private byte[] createPdf(List<PdfLine> lines) throws IOException {
        List<List<PdfLine>> pages = new ArrayList<>();
        for (int start = 0; start < lines.size(); start += 44) {
            pages.add(lines.subList(start, Math.min(start + 44, lines.size())));
        }
        List<byte[]> streams = new ArrayList<>();
        for (List<PdfLine> page : pages) {
            streams.add(pageStream(page));
        }
        return PdfDocument.write(streams, 595, 842);
    }

    private byte[] pageStream(List<PdfLine> lines) throws IOException {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        int y = 790;
        for (PdfLine line : lines) {
            stream.write(PdfDocument.ascii("BT /F" + (line.bold() ? "2" : "1") + " " + line.fontSize()
                    + " Tf 48 " + y + " Td (" + PdfDocument.escapePdf(line.text()) + ") Tj ET\n"));
            y -= line.fontSize() >= 14 ? 25 : 17;
            if (y < 48) break;
        }
        return stream.toByteArray();
    }

    private record PdfLine(String text, boolean bold, int fontSize) { }
}

