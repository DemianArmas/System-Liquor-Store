package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.exception.DataAccessException;
import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.model.CustomerPayment;
import ec.edu.espe.systemliquorstore.port.CustomerPaymentsPanel;
import ec.edu.espe.systemliquorstore.port.Navigator;
import ec.edu.espe.systemliquorstore.port.Screen;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Formatting;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;
import java.util.function.Consumer;

public final class CustomerPaymentsController extends ScreenController {

    private Screen parent;
    private CustomerPaymentsPanel view;
    private Consumer<Customer> onSelection;

    public CustomerPaymentsController(ApplicationServices services) {
        this(services, ApplicationController.navigator());
    }

    public CustomerPaymentsController(ApplicationServices services, Navigator navigator) {
        super(services, navigator);
    }

    public void initialize(Screen parent, CustomerPaymentsPanel view, Consumer<Customer> onSelection) {
        this.parent = parent;
        this.view = view;
        this.onSelection = onSelection;
        view.onSelection(this::selectCustomer);
        view.setDate(Formatting.today());
        refresh();
    }

    public void returnToMenu() {
        returnToMenu(parent);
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
        Customer customer = services.customers().findCustomer(id);
        if (customer != null) {
            if (onSelection != null) {
                onSelection.accept(customer);
            }
            view.showBalance("Selected customer: #" + id + " - " + customer.getName()
                    + " | Outstanding balance: " + Formatting.money(services.customers().getOutstandingBalance(id)));
        }
    }

    void refresh() {
        view.clearRows();
        for (Customer customer : services.customers().getCustomers()) {
            int customerId = customer.getCustomerId();
            view.addCustomer(customerId, customer.getName(), customer.getNationalId(),
                    Formatting.decimal(services.customers().getOutstandingBalance(customerId)));
        }
        for (CustomerPayment payment : services.customers().getPayments()) {
            Customer customer = services.customers().findCustomer(payment.getCustomerId());
            String name = customer == null ? "Customer #" + payment.getCustomerId() : customer.getName();
            view.addPayment(payment.getPaymentId(), payment.getCustomerId(), name,
                    payment.getDate(), Formatting.decimal(payment.getAmount()));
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

    private boolean registerPayment(Screen parent, int id, LocalDate date, String amountText) {
        if (!hasCustomer(id)) {
            return false;
        }
        if (!Validation.isValidDate(date)) {
            dialogs.warn(parent, "Enter a valid date (YYYY-MM-DD).");
            return false;
        }
        try {
            double amount = Double.parseDouble(amountText.trim());
            if (!dialogs.confirm(parent, "Record a payment of " + Formatting.money(amount) + " for customer #" + id + "?")) {
                return false;
            }
            CustomerPayment payment = services.customers().registerPayment(id, date, amount);
            dialogs.info(parent, "Payment #" + payment.getPaymentId() + " recorded. New balance: "
                    + Formatting.money(services.customers().getOutstandingBalance(id)));
            return true;
        } catch (NumberFormatException exception) {
            dialogs.warn(parent, "Enter a valid payment amount.");
        } catch (DataAccessException exception) {
            dialogs.databaseError(parent, exception);
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            dialogs.warn(parent, exception.getMessage());
        }
        return false;
    }

    private boolean hasCustomer(int id) {
        if (id >= 0) {
            return true;
        }
        dialogs.warn(parent, "Select a customer first.");
        return false;
    }

    public void editPayment() {
        changePayment(false);
    }

    public void deletePayment() {
        changePayment(true);
    }

    private void changePayment(boolean delete) {
        Integer id = view.selectedPaymentId();
        if (id == null) {
            dialogs.warn(parent, "Select a payment first.");
            return;
        }
        dialogs.runAction(parent, () -> {
            CustomerPayment payment = services.customers().findPayment(id);
            if (delete) {
                if (!dialogs.confirm(parent, "Delete payment #" + id + " and restore the outstanding balance?")) {
                    return;
                }
                services.customers().deletePayment(id);
            } else {
                var edit = dialogs.editPayment(parent, payment.getPaymentId(),
                        payment.getDate().toString(), Double.toString(payment.getAmount()));
                if (edit == null) {
                    return;
                }
                services.customers().updatePayment(id, Validation.parseDate(edit.date()),
                        Double.parseDouble(edit.value()));
            }
            view.clearAmount();
            refresh();
            view.selectCustomer(payment.getCustomerId());
        });
    }
}
