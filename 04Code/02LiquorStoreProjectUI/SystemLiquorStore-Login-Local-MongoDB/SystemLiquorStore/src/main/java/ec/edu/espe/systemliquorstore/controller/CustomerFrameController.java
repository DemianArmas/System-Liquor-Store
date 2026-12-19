package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.exception.DataAccessException;
import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.port.CustomerPaymentsPanel;
import ec.edu.espe.systemliquorstore.port.CustomerView;
import ec.edu.espe.systemliquorstore.port.Navigator;
import ec.edu.espe.systemliquorstore.port.Screen;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.util.function.BiFunction;

public final class CustomerFrameController extends ScreenController {

    private final CustomerPaymentsController payments;
    private CustomerView view;

    public CustomerFrameController() {
        this(ApplicationServices.inMemory());
    }

    public CustomerFrameController(ApplicationServices services) {
        this(services, ApplicationController.navigator());
    }

    public CustomerFrameController(ApplicationServices services, Navigator navigator) {
        this(services, navigator, CustomerPaymentsController::new);
    }

    public CustomerFrameController(ApplicationServices services, Navigator navigator,
            BiFunction<ApplicationServices, Navigator, CustomerPaymentsController> factory) {
        super(services, navigator);
        this.payments = factory.apply(services, navigator);
    }

    public void initialize(CustomerView view, CustomerPaymentsPanel paymentView) {
        this.view = view;
        payments.initialize(view, paymentView,
                customer -> view.showCustomer(customer.getName(), customer.getNationalId()));
    }

    public void returnToMenu() {
        returnToMenu(view);
    }

    public void register() {
        if (register(view, view.customerName(), view.nationalId().trim())) {
            clear();
            payments.refresh();
        }
    }

    public void update() {
        if (update(view, payments.selectedId(), view.customerName(), view.nationalId().trim())) {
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

    private boolean register(Screen parent, String name, String nationalId) {
        if (!validCustomerFields(parent, name, nationalId)) {
            return false;
        }
        if (!dialogs.confirm(parent, "Register customer " + name.trim() + "?")) {
            return false;
        }
        try {
            Customer customer = services.customers().registerCustomer(name, nationalId);
            dialogs.info(parent, "Customer registered with ID " + customer.getCustomerId() + ".");
            return true;
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            dialogs.warn(parent, exception.getMessage());
            return false;
        } catch (DataAccessException exception) {
            dialogs.warn(parent, "Could not register this customer in the database.");
            return false;
        }
    }

    private boolean update(Screen parent, int id, String name, String nationalId) {
        if (!hasCustomer(id)) {
            return false;
        }
        if (!validCustomerFields(parent, name, nationalId)) {
            return false;
        }
        if (!dialogs.confirm(parent, "Update customer #" + id + "?")) {
            return false;
        }
        try {
            services.customers().updateCustomer(id, name, nationalId);
            dialogs.info(parent, "Customer updated.");
            return true;
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            dialogs.warn(parent, exception.getMessage());
            return false;
        } catch (DataAccessException exception) {
            dialogs.warn(parent, "Could not update this customer in the database.");
            return false;
        }
    }

    private boolean validCustomerFields(Screen parent, String name, String nationalId) {
        if (!Validation.isText(name)) {
            dialogs.warn(parent, "Enter the customer's name.");
            return false;
        }
        if (!nationalId.isEmpty() && !Validation.isValidNationalId(nationalId)) {
            dialogs.warn(parent, "The national ID must contain 10 digits.");
            view.focusNationalId();
            return false;
        }
        return true;
    }

    private boolean delete(Screen parent, int id) {
        if (!hasCustomer(id) || !dialogs.confirm(parent, "Delete customer #" + id + "?")) {
            return false;
        }
        try {
            services.customers().deleteCustomer(id);
            dialogs.info(parent, "Customer deleted.");
            return true;
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            dialogs.warn(parent, exception.getMessage());
            return false;
        } catch (DataAccessException exception) {
            dialogs.warn(parent, "Could not delete this customer in the database.");
            return false;
        }
    }

    private boolean hasCustomer(int id) {
        if (id >= 0) {
            return true;
        }
        dialogs.warn(view, "Select a customer first.");
        return false;
    }

    public void editPayment() {
        payments.editPayment();
    }

    public void deletePayment() {
        payments.deletePayment();
    }
}
