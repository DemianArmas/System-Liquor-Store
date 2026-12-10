package ec.edu.espe.systemliquorstore.controller;

import com.mongodb.MongoException;
import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Supplier;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Validation;
import ec.edu.espe.systemliquorstore.view.SupplierFrame;
import ec.edu.espe.systemliquorstore.view.TableSorting;
import ec.edu.espe.systemliquorstore.view.ViewDialogs;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Owns supplier actions, selection, and table presentation. */
public final class SupplierFrameController {
    private final SupplierFrame view;
    private final StoreController store;
    private final JTextField txtName, txtContact;
    private final JTable tblSupplier;
    private DefaultTableModel tableModel;

    public SupplierFrameController(ApplicationServices services, SupplierFrame view,
            JTextField txtName, JTextField txtContact, JTable tblSupplier) {
        this.view = view; this.store = new StoreController(services);
        this.txtName = txtName; this.txtContact = txtContact; this.tblSupplier = tblSupplier;
    }

    public void initialize() {
        tableModel = (DefaultTableModel) tblSupplier.getModel();
        tblSupplier.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblSupplier.getTableHeader().setReorderingAllowed(false);
        tblSupplier.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) populateFormFromSelectedRow();
        });
        refreshSupplierTable();
    }

    private int getSelectedSupplierId() {
        int row = TableSorting.selectedModelRow(tblSupplier);
        return row < 0 ? -1 : Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)));
    }

    private void populateFormFromSelectedRow() {
        int id = getSelectedSupplierId();
        Supplier supplier = id < 0 ? null : store.findSupplier(id);
        if (supplier != null) { txtName.setText(supplier.getName()); txtContact.setText(supplier.getContact()); }
    }

    private void clearInputFields() {
        txtName.setText(""); txtContact.setText(""); tblSupplier.clearSelection(); txtName.requestFocus();
    }

    private void refreshSupplierTable() {
        tableModel.setRowCount(0);
        for (Supplier supplier : store.getSuppliers()) tableModel.addRow(new Object[]{supplier.getSupplierId(), supplier.getName(), supplier.getContact()});
    }

    public void register() {
        String name = txtName.getText(), contact = txtContact.getText();
        if (!valid(name, contact) || !ViewDialogs.confirm(view, "¿Desea registrar este proveedor?")) return;
        try {
            Supplier supplier = store.registerSupplier(name, contact);
            clearInputFields(); refreshSupplierTable();
            ViewDialogs.info(view, "Proveedor registrado con ID " + supplier.getSupplierId() + ".");
        } catch (IllegalArgumentException | BusinessRuleException exception) { ViewDialogs.warn(view, exception.getMessage()); }
        catch (MongoException exception) { ViewDialogs.warn(view, "No se pudo registrar el proveedor en MongoDB."); }
    }

    public void update() {
        int id = getSelectedSupplierId();
        if (id < 0) { ViewDialogs.warn(view, "Seleccione un proveedor de la tabla."); return; }
        if (!valid(txtName.getText(), txtContact.getText())
                || !ViewDialogs.confirm(view, "¿Desea actualizar los datos del proveedor seleccionado?")) return;
        try {
            store.updateSupplier(id, txtName.getText(), txtContact.getText()); clearInputFields(); refreshSupplierTable();
            ViewDialogs.info(view, "Proveedor actualizado correctamente.");
        } catch (IllegalArgumentException | BusinessRuleException exception) { ViewDialogs.warn(view, exception.getMessage()); }
        catch (MongoException | IllegalStateException exception) { ViewDialogs.warn(view, "No se pudo actualizar el proveedor en MongoDB."); }
    }

    public void delete() {
        int id = getSelectedSupplierId();
        if (id < 0) { ViewDialogs.warn(view, "Seleccione un proveedor de la tabla."); return; }
        if (!ViewDialogs.confirm(view, "¿Desea eliminar el proveedor seleccionado?")) return;
        try {
            store.deleteSupplier(id); clearInputFields(); refreshSupplierTable();
            ViewDialogs.info(view, "Proveedor eliminado correctamente.");
        } catch (IllegalArgumentException | BusinessRuleException exception) { ViewDialogs.warn(view, exception.getMessage()); }
        catch (MongoException | IllegalStateException exception) { ViewDialogs.warn(view, "No se pudo eliminar el proveedor en MongoDB."); }
    }

    public void clear() { clearInputFields(); }

    private boolean valid(String name, String contact) {
        if (Validation.isText(name) && Validation.isText(contact)) return true;
        ViewDialogs.warn(view, "El nombre y el contacto del proveedor son obligatorios."); return false;
    }
}
