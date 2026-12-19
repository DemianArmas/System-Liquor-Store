package ec.edu.espe.systemliquorstore.ui;

import ec.edu.espe.systemliquorstore.port.CustomerPaymentsPanel;
import java.time.LocalDate;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public final class CustomerPaymentsView implements CustomerPaymentsPanel {

    private final JTable customers;
    private final JTable payments;
    private final DefaultTableModel customerModel;
    private final DefaultTableModel paymentModel;
    private final JLabel selectedCustomer;
    private final JTextField amount;
    private final JTextField date;

    public CustomerPaymentsView(JTable customers, JTable payments, JLabel selectedCustomer, JTextField amount, JTextField date) {
        this.customers = customers;
        this.payments = payments;
        this.customerModel = (DefaultTableModel) customers.getModel();
        this.paymentModel = (DefaultTableModel) payments.getModel();
        this.selectedCustomer = selectedCustomer;
        this.amount = amount;
        this.date = date;
        TableSorting.singleSelection(customers);
        TableSorting.singleSelection(payments);
        TableSorting.install(customers, 0, 3);
        TableSorting.install(payments, 0, 1, 4);
        CalendarInput.install(date);
        InputHints.install(amount, "e.g. 12.50", "Enter a payment amount in USD.");
    }

    public void onSelection(Runnable action) {
        TableSorting.onSelection(customers, action);
    }

    public int selectedId() {
        return TableSorting.selectedId(customers);
    }

    public void selectCustomer(int id) {
        for (int row = 0; row < customerModel.getRowCount(); row++) {
            if (Integer.valueOf(id).equals(customerModel.getValueAt(row, 0))) {
                int viewRow = customers.convertRowIndexToView(row);
                if (viewRow >= 0) {
                    customers.setRowSelectionInterval(viewRow, viewRow);
                }
                break;
            }
        }
    }

    public void setDate(String value) {
        date.setText(value);
    }

    public String date() {
        return date.getText();
    }

    public String amount() {
        return amount.getText();
    }

    public void clearAmount() {
        amount.setText("");
    }

    public void showSelectionPrompt() {
        selectedCustomer.setText("Select a customer to record a payment.");
    }

    public void showBalance(String message) {
        selectedCustomer.setText(message);
    }

    public void clearRows() {
        customerModel.setRowCount(0);
        paymentModel.setRowCount(0);
    }

    public void addCustomer(int id, String name, String nationalId, String balance) {
        customerModel.addRow(new Object[]{id, name, nationalId, balance});
    }

    public void addPayment(int id, int customerId, String name, LocalDate date, String amount) {
        paymentModel.addRow(new Object[]{id, customerId, name, date, amount});
    }

    public Integer selectedPaymentId() {
        return (Integer) TableSorting.selectedValue(payments, 0);
    }
}
