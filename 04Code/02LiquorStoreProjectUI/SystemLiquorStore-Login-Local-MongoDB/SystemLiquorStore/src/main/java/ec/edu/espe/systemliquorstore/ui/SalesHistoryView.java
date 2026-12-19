package ec.edu.espe.systemliquorstore.ui;

import ec.edu.espe.systemliquorstore.port.SalesHistoryPanel;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public final class SalesHistoryView implements SalesHistoryPanel {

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

    public void bind(Runnable select, Runnable search, Runnable clear, Runnable invoice, Runnable delete) {
        TableSorting.onSelection(sales, select);
        searchButton.addActionListener(event -> search.run());
        clearButton.addActionListener(event -> clear.run());
        invoiceButton.addActionListener(event -> invoice.run());
        deleteButton.addActionListener(event -> delete.run());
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

    public void addSale(int id, LocalDate date, String seller, String payment, String customer,
            String discount, String total, String profit) {
        salesModel.addRow(new Object[]{id, date, seller, payment, customer, discount, total, profit});
    }

    public void clearDetails(String message) {
        saleSummaryArea.setText(message);
        detailsModel.setRowCount(0);
        invoiceButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    public void showDetails(String summary, boolean canDelete) {
        saleSummaryArea.setText(summary);
        detailsModel.setRowCount(0);
        invoiceButton.setEnabled(true);
        deleteButton.setEnabled(canDelete);
    }

    public void addItem(Object[] values) {
        detailsModel.addRow(values);
    }
}
