package ec.edu.espe.systemliquorstore.controller;

import com.mongodb.MongoException;
import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Supplier;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Validation;
import ec.edu.espe.systemliquorstore.view.SupplierFrame;
import ec.edu.espe.systemliquorstore.view.ViewDialogs;

public final class SupplierFrameController {

    private final ApplicationServices services;
    private final StoreController store;
    private SupplierFrame view;

    public SupplierFrameController() {
        this(ApplicationServices.inMemory());
    }

    public SupplierFrameController(ApplicationServices services) {
        this.services = services;
        this.store = new StoreController(services);
    }

    public void initialize(SupplierFrame view) {
        this.view = view;
        refreshSupplierTable();
    }

    public void returnToMenu() {
        new MainMenuController(services).returnToMenu(view);
    }

    public void selectSupplier() {
        int id = view.selectedSupplierId();
        Supplier supplier = id < 0 ? null : store.findSupplier(id);
        if (supplier != null) {
            view.showSupplier(supplier);
        }
    }

    public void clear() {
        view.clearFields();
    }

    private void refreshSupplierTable() {
        view.showSuppliers(store.getSuppliers());
    }

    public void register() {
        String name = view.supplierName();
        String contact = view.contact();
        if (!valid(name, contact) || !ViewDialogs.confirm(view, "¿Desea registrar este proveedor?")) {
            return;
        }
        try {
            Supplier supplier = store.registerSupplier(name, contact);
            view.clearFields();
            refreshSupplierTable();
            ViewDialogs.info(view, "Proveedor registrado con ID " + supplier.getSupplierId() + ".");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(view, exception.getMessage());
        } catch (MongoException exception) {
            ViewDialogs.warn(view, "No se pudo registrar el proveedor en MongoDB.");
        }
    }

    public void update() {
        int id = view.selectedSupplierId();
        if (id < 0) {
            ViewDialogs.warn(view, "Seleccione un proveedor de la tabla.");
            return;
        }
        if (!valid(view.supplierName(), view.contact())
                || !ViewDialogs.confirm(view, "¿Desea actualizar los datos del proveedor seleccionado?")) {
            return;
        }
        try {
            store.updateSupplier(id, view.supplierName(), view.contact());
            view.clearFields();
            refreshSupplierTable();
            ViewDialogs.info(view, "Proveedor actualizado correctamente.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(view, exception.getMessage());
        } catch (MongoException | IllegalStateException exception) {
            ViewDialogs.warn(view, "No se pudo actualizar el proveedor en MongoDB.");
        }
    }

    public void delete() {
        int id = view.selectedSupplierId();
        if (id < 0) {
            ViewDialogs.warn(view, "Seleccione un proveedor de la tabla.");
            return;
        }
        if (!ViewDialogs.confirm(view, "¿Desea eliminar el proveedor seleccionado?")) {
            return;
        }
        try {
            store.deleteSupplier(id);
            view.clearFields();
            refreshSupplierTable();
            ViewDialogs.info(view, "Proveedor eliminado correctamente.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(view, exception.getMessage());
        } catch (MongoException | IllegalStateException exception) {
            ViewDialogs.warn(view, "No se pudo eliminar el proveedor en MongoDB.");
        }
    }

    private boolean valid(String name, String contact) {
        if (Validation.isText(name) && Validation.isText(contact)) {
            return true;
        }
        ViewDialogs.warn(view, "El nombre y el contacto del proveedor son obligatorios.");
        return false;
    }
}
