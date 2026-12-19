package ec.edu.espe.systemliquorstore.controller;

import com.mongodb.MongoException;
import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Validation;
import ec.edu.espe.systemliquorstore.view.CustomerFrame;
import ec.edu.espe.systemliquorstore.view.CustomerPaymentsView;
import ec.edu.espe.systemliquorstore.view.ViewDialogs;
import java.awt.Component;

public final class CustomerFrameController {

    private final ApplicationServices services;
    private final StoreController store;
    private final CustomerPaymentsController payments;
    private CustomerFrame view;

    public CustomerFrameController() {
        this(ApplicationServices.inMemory());
    }

    public CustomerFrameController(ApplicationServices services) {
        this.services = services;
        this.store = new StoreController(services);
        this.payments = new CustomerPaymentsController(services);
    }

    public void initialize(CustomerFrame view, CustomerPaymentsView paymentView) {
        this.view = view;
        payments.initialize(view, paymentView, view::showCustomer);
    }

    public void returnToMenu() {
        new MainMenuController(services).returnToMenu(view);
    }

    public void register() {
        if (register(view, view.customerName(), view.cedula().trim())) {
            clear();
            payments.refresh();
        }
    }

    public void update() {
        if (update(view, payments.selectedId(), view.customerName(), view.cedula().trim())) {
            clear();
            payments.refresh();
        }
    }

    public void delete() {
        if (delete(view, payments.selectedId())) {
            clear();
            payments.refresh();
        }
    }

    public void registerPayment() {
        payments.registerPayment();
    }

    public void clear() {
        view.clearFields();
    }

    private boolean register(Component parent, String name, String cedula) {
        if (!validCustomerFields(parent, name, cedula)) {
            return false;
        }
        if (!ViewDialogs.confirm(parent, "¿Registrar cliente " + name.trim() + "?")) {
            return false;
        }
        try {
            Customer customer = store.registerCustomer(name, cedula);
            ViewDialogs.info(parent, "Cliente registrado con ID " + customer.getCustomerId() + ".");
            return true;
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(parent, exception.getMessage());
            return false;
        } catch (MongoException exception) {
            ViewDialogs.warn(parent, "No se pudo registrar el cliente en MongoDB.");
            return false;
        }
    }

    private boolean update(Component parent, int id, String name, String cedula) {
        if (!hasCustomer(id)) {
            return false;
        }
        if (!validCustomerFields(parent, name, cedula)) {
            return false;
        }
        if (!ViewDialogs.confirm(parent, "¿Actualizar datos del cliente #" + id + "?")) {
            return false;
        }
        try {
            store.updateCustomer(id, name, cedula);
            ViewDialogs.info(parent, "Cliente actualizado correctamente.");
            return true;
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(parent, exception.getMessage());
            return false;
        } catch (MongoException exception) {
            ViewDialogs.warn(parent, "No se pudo actualizar el cliente en MongoDB.");
            return false;
        }
    }

    private boolean validCustomerFields(Component parent, String name, String cedula) {
        if (!Validation.isText(name)) {
            ViewDialogs.warn(parent, "El nombre del cliente es obligatorio.");
            return false;
        }
        if (!cedula.isEmpty() && !Validation.isValidCedula(cedula)) {
            ViewDialogs.warn(parent, "La cédula debe tener 10 dígitos.");
            view.focusCedula();
            return false;
        }
        return true;
    }

    private boolean delete(Component parent, int id) {
        if (!hasCustomer(id) || !ViewDialogs.confirm(parent, "¿Eliminar cliente #" + id + "?")) {
            return false;
        }
        try {
            store.deleteCustomer(id);
            ViewDialogs.info(parent, "Cliente eliminado correctamente.");
            return true;
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(parent, exception.getMessage());
            return false;
        } catch (MongoException exception) {
            ViewDialogs.warn(parent, "No se pudo eliminar el cliente en MongoDB.");
            return false;
        }
    }

    private boolean hasCustomer(int id) {
        if (id >= 0) {
            return true;
        }
        ViewDialogs.warn(view, "Seleccione un cliente de la tabla.");
        return false;
    }
}
