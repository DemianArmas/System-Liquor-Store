package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.service.ReportService.BestSellerRow;
import ec.edu.espe.systemliquorstore.service.ReportService.PdfType;
import ec.edu.espe.systemliquorstore.service.ReportService.PeriodSummary;
import ec.edu.espe.systemliquorstore.ui.ViewDialogs;
import ec.edu.espe.systemliquorstore.util.Validation;
import ec.edu.espe.systemliquorstore.view.ReportFrame;
import java.awt.Component;
import java.awt.Desktop;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public final class ReportFrameController {

    private final ApplicationServices services;
    private final StoreController store;
    private ReportFrame view;

    public ReportFrameController() {
        this(ApplicationServices.inMemory());
    }

    public ReportFrameController(ApplicationServices services) {
        this.services = services;
        this.store = new StoreController(services);
    }

    public void initialize(ReportFrame view) {
        this.view = view;
        LocalDate today = LocalDate.now();
        view.setPeriod(today.withDayOfMonth(1).toString(), today.toString());
        view.setExportDirectory("reports");
        for (PdfType type : PdfType.values()) {
            view.addPdfType(type.toString());
        }
        refresh();
    }

    public void refresh() {
        PeriodReport report = loadPeriod(view, Validation.parseDate(view.startDate()),
                Validation.parseDate(view.endDate()));
        if (report == null) {
            return;
        }
        PeriodSummary summary = report.summary();
        view.showSummary(summary.salesCount(), summary.totalSales(), summary.totalGrossProfit(),
                summary.averageMarginPercentage());
        view.clearBestSellers();
        int position = 1;
        for (BestSellerRow row : report.bestSellers()) {
            view.addBestSeller(position++, row.productCode(), row.productName(), row.unitsSold(),
                    row.totalRevenue(), row.totalGrossProfit());
        }
    }

    public void chooseExportDirectoryForm() {
        String directory = ViewDialogs.chooseExportDirectory(view);
        if (directory != null) {
            view.setExportDirectory(directory);
        }
    }

    public void exportSelectedPdf() {
        exportPdf(view, PdfType.values()[view.selectedPdfIndex()],
                view.exportDirectory().trim(),
                Validation.parseDate(view.startDate()),
                Validation.parseDate(view.endDate()));
    }

    public void exportInventoryForm() {
        exportInventory(view, view.exportDirectory().trim());
    }

    public void exportSalesForm() {
        exportSales(view, view.exportDirectory().trim(),
                Validation.parseDate(view.startDate()), Validation.parseDate(view.endDate()));
    }

    public void exportBalancesForm() {
        exportBalances(view, view.exportDirectory().trim());
    }

    public void exportFromMenu(ReportExportAction export) {
        String directory = ViewDialogs.chooseExportDirectory(view);
        if (directory == null) {
            return;
        }
        view.setExportDirectory(directory);
        LocalDate start = Validation.parseDate(view.startDate());
        LocalDate end = Validation.parseDate(view.endDate());
        switch (export) {
            case INVENTORY_CSV -> exportInventory(view, directory);
            case SALES_CSV -> exportSales(view, directory, start, end);
            case BALANCES_CSV -> exportBalances(view, directory);
            case PERIOD_PDF -> exportPdf(view, PdfType.PERIOD, directory, start, end);
        }
    }

    public void returnToMenu() {
        new MainMenuController(services).returnToMenu(view);
    }

    public record PeriodReport(PeriodSummary summary, List<BestSellerRow> bestSellers) {
    }

    public PeriodReport loadPeriod(Component parent, LocalDate start, LocalDate end) {
        try {
            return new PeriodReport(store.summarizePeriod(start, end), store.getBestSellers(start, end));
        } catch (IllegalArgumentException exception) {
            ViewDialogs.warn(parent, exception.getMessage());
            return null;
        }
    }

    public void exportPdf(Component parent, PdfType type, String directory, LocalDate start, LocalDate end) {
        exportAndOpen(parent, "No se pudo exportar el PDF",
                () -> store.exportPdf(type, directory, start, end));
    }

    public void exportInventory(Component parent, String directory) {
        exportAndOpen(parent, "No se pudo exportar el inventario",
                () -> store.exportInventoryCsv(directory));
    }

    public void exportSales(Component parent, String directory, LocalDate start, LocalDate end) {
        exportAndOpen(parent, "No se pudo exportar las ventas",
                () -> store.exportSalesCsv(directory, start, end));
    }

    public void exportBalances(Component parent, String directory) {
        exportAndOpen(parent, "No se pudo exportar los saldos",
                () -> store.exportCustomerBalancesCsv(directory));
    }

    private void exportAndOpen(Component parent, String failureMessage, ReportExport exporter) {
        Path file;
        try {
            file = exporter.save().toAbsolutePath().normalize();
        } catch (IOException | IllegalArgumentException exception) {
            ViewDialogs.warn(parent, failureMessage + ": " + exception.getMessage());
            return;
        }

        try {
            openReport(file);
        } catch (IOException | IllegalArgumentException | UnsupportedOperationException | SecurityException exception) {
            ViewDialogs.warn(parent, "El reporte se guardó, pero no se pudo abrir automáticamente.\n"
                    + "Puedes abrirlo desde esta ubicación:\n" + file);
        }
    }

    private static void openReport(Path file) throws IOException {
        if (!Desktop.isDesktopSupported()) {
            throw new UnsupportedOperationException();
        }
        Desktop desktop = Desktop.getDesktop();
        if (!desktop.isSupported(Desktop.Action.OPEN)) {
            throw new UnsupportedOperationException();
        }
        desktop.open(file.toFile());
    }

    @FunctionalInterface
    private interface ReportExport {
        Path save() throws IOException;
    }
}
