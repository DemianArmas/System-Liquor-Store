package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.port.Navigator;
import ec.edu.espe.systemliquorstore.port.ReportView;
import ec.edu.espe.systemliquorstore.port.Screen;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.service.ReportService.BestSellerRow;
import ec.edu.espe.systemliquorstore.service.ReportService.PdfType;
import ec.edu.espe.systemliquorstore.service.ReportService.PeriodSummary;
import ec.edu.espe.systemliquorstore.util.Formatting;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.awt.Desktop;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public final class ReportFrameController extends ScreenController {

    private ReportView view;

    public ReportFrameController() {
        this(ApplicationServices.inMemory());
    }

    public ReportFrameController(ApplicationServices services) {
        this(services, ApplicationController.navigator());
    }

    public ReportFrameController(ApplicationServices services, Navigator navigator) {
        super(services, navigator);
    }

    public void initialize(ReportView view) {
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
        view.showSummary(summary.salesCount(), Formatting.money(summary.totalSales()),
                Formatting.money(summary.totalGrossProfit()), Formatting.decimal(summary.averageMarginPercentage()) + "%");
        view.clearBestSellers();
        int position = 1;
        for (BestSellerRow row : report.bestSellers()) {
            view.addBestSeller(position++, row.productCode(), row.productName(), row.unitsSold(),
                    Formatting.decimal(row.totalRevenue()), Formatting.decimal(row.totalGrossProfit()));
        }
    }

    public void chooseExportDirectoryForm() {
        String directory = dialogs.chooseExportDirectory(view);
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
        String directory = dialogs.chooseExportDirectory(view);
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
        returnToMenu(view);
    }

    public record PeriodReport(PeriodSummary summary, List<BestSellerRow> bestSellers) {
    }

    public PeriodReport loadPeriod(Screen parent, LocalDate start, LocalDate end) {
        try {
            return new PeriodReport(services.reports().summarizePeriod(start, end), services.reports().getBestSellers(start, end));
        } catch (IllegalArgumentException exception) {
            dialogs.warn(parent, exception.getMessage());
            return null;
        }
    }

    public void exportPdf(Screen parent, PdfType type, String directory, LocalDate start, LocalDate end) {
        exportAndOpen(parent, "Could not export PDF",
                () -> services.reports().exportPdf(type, directory, start, end));
    }

    public void exportInventory(Screen parent, String directory) {
        exportAndOpen(parent, "Could not export inventory",
                () -> services.reports().exportInventoryCsv(directory));
    }

    public void exportSales(Screen parent, String directory, LocalDate start, LocalDate end) {
        exportAndOpen(parent, "Could not export sales",
                () -> services.reports().exportSalesCsv(directory, start, end));
    }

    public void exportBalances(Screen parent, String directory) {
        exportAndOpen(parent, "Could not export balances",
                () -> services.reports().exportCustomerBalancesCsv(directory));
    }

    private void exportAndOpen(Screen parent, String failureMessage, ReportExport exporter) {
        Path file;
        try {
            file = exporter.save().toAbsolutePath().normalize();
        } catch (IOException | IllegalArgumentException exception) {
            dialogs.warn(parent, failureMessage + ": " + exception.getMessage());
            return;
        }

        try {
            openReport(file);
        } catch (IOException | IllegalArgumentException | UnsupportedOperationException | SecurityException exception) {
            dialogs.warn(parent, "The report was saved but could not be opened automatically.\n"
                    + "Open it from this location:\n" + file);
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
