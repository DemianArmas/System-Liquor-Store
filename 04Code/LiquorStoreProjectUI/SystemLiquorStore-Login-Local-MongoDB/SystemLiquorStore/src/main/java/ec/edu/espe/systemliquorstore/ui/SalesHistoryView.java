package ec.edu.espe.systemliquorstore.ui;

import ec.edu.espe.systemliquorstore.controller.SalesHistoryController;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.SaleItem;
import ec.edu.espe.systemliquorstore.util.Formatting;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public final class SalesHistoryView {

    private final JTextField searchDate;
    private final JTable sales;
    private final DefaultTableModel salesModel;
    private final DefaultTableModel detailsModel;
    private final JTextArea saleSummaryArea;
    private final JButton searchButton;
    private final JButton clearButton;
    private final JButton invoiceButton;
    private final JButton deleteButton;

    public SalesHistoryView(JTextField searchDate, JTable sales, JTable details, JTextArea summary,
            JButton search, JButton clear, JButton invoice, JButton delete) {
        this.searchDate = searchDate;
        this.sales = sales;
        this.salesModel = (DefaultTableModel) sales.getModel();
        this.detailsModel = (DefaultTableModel) details.getModel();
        this.saleSummaryArea = summary;
        this.searchButton = search;
        this.clearButton = clear;
        this.invoiceButton = invoice;
        this.deleteButton = delete;
        TableSorting.singleSelection(sales);
        TableSorting.install(sales, 0, 5, 6, 7);
        TableSorting.install(details, 2, 3, 4);
        CalendarInput.install(searchDate);
    }

    public void bind(SalesHistoryController controller) {
        TableSorting.onSelection(sales, controller::showSelectedSaleDetails);
        searchButton.addActionListener(event -> controller.searchByDate());
        clearButton.addActionListener(event -> controller.clearSearch());
        invoiceButton.addActionListener(event -> controller.invoiceSelected());
        deleteButton.addActionListener(event -> controller.deleteSelected());
    }

    public void setDeleteVisible(boolean visible) {
        deleteButton.setVisible(visible);
    }

    public String searchDate() {
        return searchDate.getText();
    }

    public void clearSearchDate() {
        searchDate.setText("");
    }

    public int selectedRow() {
        return TableSorting.selectedModelRow(sales);
    }

    public void selectFirstSale() {
        sales.setRowSelectionInterval(0, 0);
    }

    public void clearSales() {
        salesModel.setRowCount(0);
    }

    public void addSale(Sale sale, String customerName) {
        salesModel.addRow(new Object[]{
            sale.getSaleId(),
            sale.getDate(),
            "OWNER".equals(sale.getSeller()) ? "Propietario" : "Empleado",
            "CASH".equals(sale.getPaymentType()) ? "Contado" : "Crédito",
            customerName,
            String.format(Locale.US, "%.1f%%", sale.getDiscountPercentage()),
            String.format(Locale.US, "%.2f", sale.getTotalAmount()),
            String.format(Locale.US, "%.2f", sale.calculateGrossProfit())
        });
    }

    public void clearDetails(String message) {
        saleSummaryArea.setText(message);
        detailsModel.setRowCount(0);
        invoiceButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    public void showDetails(Sale sale, String customerName, boolean canDelete) {
        saleSummaryArea.setText("Venta #" + sale.getSaleId() + "    Fecha: " + sale.getDate()
                + "\nVendedor: " + sale.getSeller() + "    Pago: " + sale.getPaymentType()
                + "\nCliente: " + customerName + "    Edad verificada: " + (sale.isAgeVerified() ? "Sí" : "No")
                + "\nSubtotal: " + Formatting.money(sale.getSubtotal())
                + "    Descuento: " + String.format(Locale.US, "%.1f%%", sale.getDiscountPercentage())
                + " (" + Formatting.money(sale.getDiscountAmount()) + ")"
                + "    Total: " + Formatting.money(sale.getTotalAmount())
                + "    Ganancia bruta: " + Formatting.money(sale.calculateGrossProfit()));
        detailsModel.setRowCount(0);
        for (SaleItem item : sale.getItems()) {
            detailsModel.addRow(new Object[]{
                item.getProductCode(),
                item.getProductName(),
                item.getQuantity(),
                String.format(Locale.US, "%.2f", item.getUnitSellingPrice()),
                String.format(Locale.US, "%.2f", item.calculateSubtotal())
            });
        }
        invoiceButton.setEnabled(true);
        deleteButton.setEnabled(canDelete);
    }
}
