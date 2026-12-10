package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.service.ReportService.BestSellerRow;
import ec.edu.espe.systemliquorstore.service.ReportService.PeriodSummary;
import ec.edu.espe.systemliquorstore.service.ReportService.PdfType;
import ec.edu.espe.systemliquorstore.view.ViewDialogs;
import ec.edu.espe.systemliquorstore.view.ReportFrame;
import java.awt.Component;
import java.awt.Desktop;
import java.util.Locale;
import java.time.LocalDate;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import javax.swing.JFileChooser;

/** Handles report queries, export actions, and their user feedback. */
public final class ReportFrameController {
    private final StoreController store;
    private ReportFrame view;
    private JTextField startField, endField;
    private JLabel salesCount, totalSales, grossProfit, margin;
    private DefaultTableModel sellersModel;

    public ReportFrameController(ApplicationServices services) { store = new StoreController(services); }

    public void bind(ReportFrame view, JTextField start, JTextField end, JLabel salesCount, JLabel totalSales,
            JLabel grossProfit, JLabel margin, JTable sellersTable) {
        this.view=view; this.startField=start; this.endField=end; this.salesCount=salesCount;
        this.totalSales=totalSales; this.grossProfit=grossProfit; this.margin=margin;
        sellersModel=(DefaultTableModel)sellersTable.getModel();
    }

    public void refresh() {
        PeriodReport report=loadPeriod(view,startField.getText().trim(),endField.getText().trim());
        if(report==null)return;
        var summary=report.summary(); salesCount.setText("Ventas Completadas: "+summary.salesCount());
        totalSales.setText("Ingresos Netos: "+ViewDialogs.money(summary.totalSales()));
        grossProfit.setText("Ganancia Bruta: "+ViewDialogs.money(summary.totalGrossProfit()));
        margin.setText("Margen Promedio: "+String.format(Locale.US,"%.2f%%",summary.averageMarginPercentage()));
        sellersModel.setRowCount(0); var rows=report.bestSellers();
        for(int i=0;i<rows.size();i++){var row=rows.get(i);sellersModel.addRow(new Object[]{i+1,row.productCode(),row.productName(),row.unitsSold(),String.format(Locale.US,"%.2f",row.totalRevenue()),String.format(Locale.US,"%.2f",row.totalGrossProfit())});}
    }

    public void initialize(JTextField exportDirectory) {
        LocalDate today=LocalDate.now(); startField.setText(today.withDayOfMonth(1).toString());
        endField.setText(today.toString()); exportDirectory.setText("reports"); refresh();
    }

    public record PeriodReport(PeriodSummary summary, List<BestSellerRow> bestSellers) { }

    public PeriodReport loadPeriod(Component parent, String start, String end) {
        try {
            return new PeriodReport(store.summarizePeriod(start, end), store.getBestSellers(start, end));
        } catch (IllegalArgumentException exception) {
            ViewDialogs.warn(parent, exception.getMessage());
            return null;
        }
    }

    public String chooseExportDirectory(Component parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setCurrentDirectory(new File("."));
        return chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION
                ? chooser.getSelectedFile().getAbsolutePath() : null;
    }

    public void exportPdf(Component parent, PdfType type, String directory, String start, String end) {
        exportAndOpen(parent, "No se pudo exportar el PDF",
                () -> store.exportPdf(type, directory, start, end));
    }

    public void exportInventory(Component parent, String directory) {
        exportAndOpen(parent, "No se pudo exportar el inventario",
                () -> store.exportInventoryCsv(directory));
    }

    public void exportSales(Component parent, String directory, String start, String end) {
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
