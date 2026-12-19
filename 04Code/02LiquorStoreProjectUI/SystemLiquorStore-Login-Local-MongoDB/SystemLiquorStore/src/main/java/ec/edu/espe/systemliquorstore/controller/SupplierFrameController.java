package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.exception.DataAccessException;
import ec.edu.espe.systemliquorstore.model.Supplier;
import ec.edu.espe.systemliquorstore.port.Navigator;
import ec.edu.espe.systemliquorstore.port.SupplierView;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Validation;

public final class SupplierFrameController extends ScreenController {

    private SupplierView view;

    public SupplierFrameController() {
        this(ApplicationServices.inMemory());
    }

    public SupplierFrameController(ApplicationServices services) {
        this(services, ApplicationController.navigator());
    }

    public SupplierFrameController(ApplicationServices services, Navigator navigator) {
        super(services, navigator);
    }

    public void initialize(SupplierView view) {
        this.view = view;
        refreshSupplierTable();
    }

    public void returnToMenu() {
        returnToMenu(view);
    }

    public void selectSupplier() {
        int id = view.selectedSupplierId();
        Supplier supplier = id < 0 ? null : services.suppliers().findSupplier(id);
        if (supplier != null) {
            view.showSupplier(supplier.getName(), supplier.getContact());
        }
    }

    public void clear() {
        view.clearFields();
    }

    private void refreshSupplierTable() {
        view.clearSuppliers();
        for (Supplier supplier : services.suppliers().getSuppliers()) {
            view.addSupplierRow(supplier.getSupplierId(), supplier.getName(), supplier.getContact());
        }
    }

    public void register() {
        String name = view.supplierName();
        String contact = view.contact();
        if (!valid(name, contact) || !dialogs.confirm(view, "Register this supplier?")) {
            return;
        }
        try {
            Supplier supplier = services.suppliers().registerSupplier(name, contact);
            view.clearFields();
            refreshSupplierTable();
            dialogs.info(view, "Supplier registered with ID " + supplier.getSupplierId() + ".");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            dialogs.warn(view, exception.getMessage());
        } catch (DataAccessException exception) {
            dialogs.warn(view, "Could not register the supplier in the database.");
        }
    }

    public void update() {
        int id = view.selectedSupplierId();
        if (id < 0) {
            dialogs.warn(view, "Select a supplier.");
            return;
        }
        if (!valid(view.supplierName(), view.contact())
                || !dialogs.confirm(view, "Update the selected supplier?")) {
            return;
        }
        try {
            services.suppliers().updateSupplier(id, view.supplierName(), view.contact());
            view.clearFields();
            refreshSupplierTable();
            dialogs.info(view, "Supplier updated.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            dialogs.warn(view, exception.getMessage());
        } catch (DataAccessException | IllegalStateException exception) {
            dialogs.warn(view, "Could not update the supplier in the database.");
        }
    }

    public void delete() {
        int id = view.selectedSupplierId();
        if (id < 0) {
            dialogs.warn(view, "Select a supplier.");
            return;
        }
        if (!dialogs.confirm(view, "Delete the selected supplier?")) {
            return;
        }
        try {
            services.suppliers().deleteSupplier(id);
            view.clearFields();
            refreshSupplierTable();
            dialogs.info(view, "Supplier deleted.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            dialogs.warn(view, exception.getMessage());
        } catch (DataAccessException | IllegalStateException exception) {
            dialogs.warn(view, "Could not delete the supplier in the database.");
        }
    }

    private boolean valid(String name, String contact) {
        if (Validation.isText(name) && Validation.isText(contact)) {
            return true;
        }
        dialogs.warn(view, "Enter the supplier name and contact.");
        return false;
    }
}
