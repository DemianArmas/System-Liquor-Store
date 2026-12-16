package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.model.CustomerPayment;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.ui.CustomerPaymentsView;
import ec.edu.espe.systemliquorstore.ui.ViewDialogs;
import ec.edu.espe.systemliquorstore.util.Formatting;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.awt.Component;
import java.time.LocalDate;
import java.util.function.Consumer;
import javax.swing.JFrame;

public final class CustomerPaymentsController {

    private final ApplicationServices services;
    private final StoreController store;
    private JFrame parent;
    private CustomerPaymentsView view;
    private Consumer<Customer> onSelection;

    public CustomerPaymentsController(ApplicationServices services) {
        this.services = services;
        this.store = new StoreController(services);
    }

    public void initialize(JFrame parent, CustomerPaymentsView view, Consumer<Customer> onSelection) {
        this.parent = parent;
        this.view = view;
        this.onSelection = onSelection;
        view.onSelection(this::selectCustomer);
        view.setDate(Formatting.today());
        refresh();
    }

    public void returnToMenu() {
        new MainMenuController(services).returnToMenu(parent);
    }

    int selectedId() {
        return view.selectedId();
    }

    private void selectCustomer() {
        int id = selectedId();
        if (id < 0) {
            view.showSelectionPrompt();
            return;
        }
        Customer customer = store.findCustomer(id);
        if (customer != null) {
            if (onSelection != null) {
                onSelection.accept(customer);
            }
            view.showBalance(customer, store.getOutstandingBalance(id));
        }
    }

    void refresh() {
        view.clearRows();
        for (Customer customer : store.getCustomers()) {
            view.addCustomer(customer, store.getOutstandingBalance(customer.getCustomerId()));
        }
        for (CustomerPayment payment : store.getPayments()) {
            Customer customer = store.findCustomer(payment.getCustomerId());
            String name = customer == null ? "Cliente #" + payment.getCustomerId() : customer.getName();
            view.addPayment(payment, name);
        }
    }

    public void registerPayment() {
        int id = selectedId();
        if (registerPayment(parent, id, Validation.parseDate(view.date()), view.amount())) {
            view.clearAmount();
            refresh();
            view.selectCustomer(id);
        }
    }

    private boolean registerPayment(Component parent, int id, LocalDate date, String amountText) {
        if (!hasCustomer(id)) {
            return false;
        }
        if (!Validation.isValidDate(date)) {
            ViewDialogs.warn(parent, "Ingrese una fecha válida (YYYY-MM-DD).");
            return false;
        }
        try {
            double amount = Double.parseDouble(amountText.trim());
            if (!ViewDialogs.confirm(parent, "¿Registrar abono de " + Formatting.money(amount) + " para el cliente #" + id + "?")) {
                return false;
            }
            CustomerPayment payment = store.registerPayment(id, date, amount);
            ViewDialogs.info(parent, "Abono #" + payment.getPaymentId() + " registrado. Nuevo saldo: "
                    + Formatting.money(store.getOutstandingBalance(id)));
            return true;
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(parent, "Ingrese un monto numérico válido para el abono.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(parent, exception.getMessage());
        }
        return false;
    }

    private boolean hasCustomer(int id) {
        if (id >= 0) {
            return true;
        }
        ViewDialogs.warn(parent, "Seleccione un cliente de la tabla.");
        return false;
    }
}
