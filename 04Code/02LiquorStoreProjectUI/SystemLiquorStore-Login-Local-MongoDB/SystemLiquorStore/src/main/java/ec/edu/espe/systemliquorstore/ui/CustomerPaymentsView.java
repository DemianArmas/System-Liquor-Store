package ec.edu.espe.systemliquorstore.ui;

import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.model.CustomerPayment;
import ec.edu.espe.systemliquorstore.util.Formatting;
import java.util.Locale;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public final class CustomerPaymentsView {

    private final JTable customers;
    private final DefaultTableModel customerModel;
    private final DefaultTableModel paymentModel;
    private final JLabel selectedCustomer;
    private final JTextField amount;
    private final JTextField date;

    public CustomerPaymentsView(JTable customers, JTable payments, JLabel selectedCustomer, JTextField amount, JTextField date) {
        this.customers = customers;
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
        InputHints.install(amount, "Ej. 12.50", "Ingresa el abono en dólares. Ejemplo 12.50.");
    }

    public void onSelection(Runnable action) {
        TableSorting.onSelection(customers, action);
    }

    public int selectedId() {
        Object id = TableSorting.selectedValue(customers, 0);
        return id == null ? -1 : Integer.parseInt(id.toString());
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
        selectedCustomer.setText("Seleccione un cliente de la tabla para registrar un abono.");
    }

    public void showBalance(Customer customer, double balance) {
        selectedCustomer.setText("Cliente seleccionado: #" + customer.getCustomerId() + " - " + customer.getName()
                + " | Saldo pendiente: " + Formatting.money(balance));
    }

    public void clearRows() {
        customerModel.setRowCount(0);
        paymentModel.setRowCount(0);
    }

    public void addCustomer(Customer customer, double balance) {
        customerModel.addRow(new Object[]{
            customer.getCustomerId(), customer.getName(), customer.getCedula(), String.format(Locale.US, "%.2f", balance)
        });
    }

    public void addPayment(CustomerPayment payment, String name) {
        paymentModel.addRow(new Object[]{
            payment.getPaymentId(), payment.getCustomerId(), name, payment.getDate(),
            String.format(Locale.US, "%.2f", payment.getAmount())
        });
    }
}
