package ec.edu.espe.systemliquorstore.controller;

import com.mongodb.MongoException;
import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.model.CustomerPayment;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Validation;
import ec.edu.espe.systemliquorstore.view.TableSorting;
import ec.edu.espe.systemliquorstore.view.ViewDialogs;
import java.awt.Component;
import java.util.Locale;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public final class CustomerFrameController {
    private final Component view;
    private final StoreController store;
    private final JTextField txtName, txtCedula, txtPaymentAmount, txtPaymentDate;
    private final JLabel lblSelectedCustomer;
    private final JTable tblCustomer, tblPayments;
    private final DefaultTableModel customerModel, paymentModel;

    public CustomerFrameController(ApplicationServices services, Component view,
            JTextField txtName, JTextField txtCedula, JTextField txtPaymentAmount, JTextField txtPaymentDate,
            JLabel lblSelectedCustomer, JTable tblCustomer, JTable tblPayments) {
        this.view = view; this.store = new StoreController(services); this.txtName = txtName;
        this.txtCedula = txtCedula;
        this.txtPaymentAmount = txtPaymentAmount; this.txtPaymentDate = txtPaymentDate;
        this.lblSelectedCustomer = lblSelectedCustomer; this.tblCustomer = tblCustomer; this.tblPayments = tblPayments;
        this.customerModel = (DefaultTableModel) tblCustomer.getModel();
        this.paymentModel = (DefaultTableModel) tblPayments.getModel();
    }

    public CustomerFrameController(ApplicationServices services, Component view,
            JTextField txtPaymentAmount, JTextField txtPaymentDate, JLabel lblSelectedCustomer,
            JTable tblCustomer, JTable tblPayments) {
        this(services, view, null, null, txtPaymentAmount, txtPaymentDate, lblSelectedCustomer, tblCustomer, tblPayments);
    }

    public void initialize() {
        tblCustomer.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblCustomer.getTableHeader().setReorderingAllowed(false);
        tblPayments.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPayments.getTableHeader().setReorderingAllowed(false);
        tblCustomer.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) populateSelectedCustomer(); });
        txtPaymentDate.setText(ViewDialogs.today());
        refreshAll();
    }

    private int selectedId() {
        int row = TableSorting.selectedModelRow(tblCustomer);
        return row < 0 ? -1 : Integer.parseInt(String.valueOf(customerModel.getValueAt(row, 0)));
    }
    private void populateSelectedCustomer() {
        int id = selectedId();
        if (id < 0) {
            lblSelectedCustomer.setText("Seleccione un cliente de la tabla para registrar un abono.");
            return;
        }
        Customer customer = store.findCustomer(id);
        if (customer != null) {
            if (txtName != null) {
                txtName.setText(customer.getName());
                txtCedula.setText(customer.getCedula());
            }
            lblSelectedCustomer.setText("Cliente seleccionado: #" + id + " - " + customer.getName()
                    + " | Saldo pendiente: " + ViewDialogs.money(store.getOutstandingBalance(id)));
        }
    }
    private void clearFields() {
        txtName.setText(""); txtCedula.setText(""); txtPaymentAmount.setText(""); tblCustomer.clearSelection();
        lblSelectedCustomer.setText("Cliente seleccionado: Ninguno"); txtName.requestFocus();
    }
    private void refreshAll() { refreshCustomers(); refreshPayments(); }
    private void refreshCustomers() {
        customerModel.setRowCount(0);
        for (Customer c : store.getCustomers()) customerModel.addRow(new Object[]{c.getCustomerId(), c.getName(),
                c.getCedula(), String.format(Locale.US, "%.2f", store.getOutstandingBalance(c.getCustomerId()))});
    }
    private void refreshPayments() {
        paymentModel.setRowCount(0);
        for (CustomerPayment p : store.getPayments()) {
            Customer c = store.findCustomer(p.getCustomerId());
            paymentModel.addRow(new Object[]{p.getPaymentId(), p.getCustomerId(), c == null ? "Cliente #" + p.getCustomerId() : c.getName(),
                    p.getDate(), String.format(Locale.US, "%.2f", p.getAmount())});
        }
    }

    public void register() {
        if (register(view, txtName.getText(), txtCedula.getText().trim())) {
            clearFields();
            refreshAll();
        }
    }
    public void update() {
        if (update(view, selectedId(), txtName.getText(), txtCedula.getText().trim())) {
            clearFields();
            refreshAll();
        }
    }
    public void delete() { if (delete(view, selectedId())) { clearFields(); refreshAll(); } }
    public void registerPayment() {
        int id = selectedId();
        if (registerPayment(view, id, txtPaymentDate.getText().trim(), txtPaymentAmount.getText())) {
            txtPaymentAmount.setText("");
            refreshAll();
            for (int row = 0; row < customerModel.getRowCount(); row++) {
                if (Integer.valueOf(id).equals(customerModel.getValueAt(row, 0))) {
                    int viewRow = tblCustomer.convertRowIndexToView(row);
                    if (viewRow >= 0) tblCustomer.setRowSelectionInterval(viewRow, viewRow);
                    break;
                }
            }
        }
    }
    public void clear() { clearFields(); }

    private boolean register(Component parent, String name, String cedula) {
        if (!validCustomerFields(parent, name, cedula)) return false;
        if (!ViewDialogs.confirm(parent, "¿Registrar cliente " + name.trim() + "?")) return false;
        try { Customer c = store.registerCustomer(name, cedula); ViewDialogs.info(parent, "Cliente registrado con ID " + c.getCustomerId() + "."); return true; }
        catch (IllegalArgumentException | BusinessRuleException ex) { ViewDialogs.warn(parent, ex.getMessage()); return false; }
        catch (MongoException ex) { ViewDialogs.warn(parent, "No se pudo registrar el cliente en MongoDB."); return false; }
    }
    private boolean update(Component parent, int id, String name, String cedula) {
        if (!hasCustomer(id)) return false;
        if (!validCustomerFields(parent, name, cedula)) return false;
        if (!ViewDialogs.confirm(parent, "¿Actualizar datos del cliente #" + id + "?")) return false;
        try { store.updateCustomer(id, name, cedula); ViewDialogs.info(parent, "Cliente actualizado correctamente."); return true; }
        catch (IllegalArgumentException | BusinessRuleException ex) { ViewDialogs.warn(parent, ex.getMessage()); return false; }
        catch (MongoException ex) { ViewDialogs.warn(parent, "No se pudo actualizar el cliente en MongoDB."); return false; }
    }
    private boolean validCustomerFields(Component parent, String name, String cedula) {
        if (!Validation.isText(name)) {
            ViewDialogs.warn(parent, "El nombre del cliente es obligatorio.");
            return false;
        }
        if (!cedula.isEmpty() && !Validation.isValidCedula(cedula)) {
            ViewDialogs.warn(parent, "La cédula debe tener 10 dígitos.");
            txtCedula.requestFocusInWindow();
            return false;
        }
        return true;
    }
    private boolean delete(Component parent, int id) {
        if (!hasCustomer(id) || !ViewDialogs.confirm(parent, "¿Eliminar cliente #" + id + "?")) return false;
        try { store.deleteCustomer(id); ViewDialogs.info(parent, "Cliente eliminado correctamente."); return true; }
        catch (IllegalArgumentException | BusinessRuleException ex) { ViewDialogs.warn(parent, ex.getMessage()); return false; }
        catch (MongoException ex) { ViewDialogs.warn(parent, "No se pudo eliminar el cliente en MongoDB."); return false; }
    }
    private boolean registerPayment(Component parent, int id, String date, String amountText) {
        if (!hasCustomer(id)) return false;
        if (!Validation.isValidDate(date)) { ViewDialogs.warn(parent, "Ingrese una fecha válida (YYYY-MM-DD)."); return false; }
        try {
            double amount = Double.parseDouble(amountText.trim());
            if (!ViewDialogs.confirm(parent, "¿Registrar abono de " + ViewDialogs.money(amount) + " para el cliente #" + id + "?")) return false;
            CustomerPayment p = store.registerPayment(id, date, amount);
            ViewDialogs.info(parent, "Abono #" + p.getPaymentId() + " registrado. Nuevo saldo: " + ViewDialogs.money(store.getOutstandingBalance(id)));
            return true;
        } catch (NumberFormatException ex) { ViewDialogs.warn(parent, "Ingrese un monto numérico válido para el abono."); }
        catch (IllegalArgumentException | BusinessRuleException ex) { ViewDialogs.warn(parent, ex.getMessage()); }
        return false;
    }
    private boolean hasCustomer(int id) { if (id >= 0) return true; ViewDialogs.warn(view, "Seleccione un cliente de la tabla."); return false; }
}
