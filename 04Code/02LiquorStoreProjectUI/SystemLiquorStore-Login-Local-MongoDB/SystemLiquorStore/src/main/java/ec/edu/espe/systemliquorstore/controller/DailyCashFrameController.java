package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.exception.DataAccessException;
import ec.edu.espe.systemliquorstore.model.CashExpense;
import ec.edu.espe.systemliquorstore.model.DailyCashRecord;
import ec.edu.espe.systemliquorstore.port.DailyCashView;
import ec.edu.espe.systemliquorstore.port.Navigator;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Formatting;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;

public final class DailyCashFrameController extends ScreenController {

    private DailyCashView view;

    public DailyCashFrameController() {
        this(ApplicationServices.inMemory());
    }

    public DailyCashFrameController(ApplicationServices services) {
        this(services, ApplicationController.navigator());
    }

    public DailyCashFrameController(ApplicationServices services, Navigator navigator) {
        super(services, navigator);
    }

    public void initialize(DailyCashView view) {
        this.view = view;
        view.setDate(Formatting.today());
        refresh();
    }

    public void returnToMenu() {
        returnToMenu(view);
    }

    public void refresh() {
        LocalDate selectedDate = Validation.parseDate(view.date());
        if (!Validation.isValidDate(selectedDate)) {
            dialogs.warn(view, "Enter a valid date (YYYY-MM-DD).");
            return;
        }
        DailyCashRecord record = services.dailyCash().findByDate(selectedDate);
        view.showReceipts(Formatting.money(services.dailyCash().getCashSalesTotalForDate(selectedDate)),
                Formatting.money(services.dailyCash().getCustomerPaymentsTotalForDate(selectedDate)));
        if (record == null) {
            view.showRegisterStatus("Status: No cash register open for " + selectedDate, false);
            String zero = Formatting.money(0);
            view.showTotals(zero, zero, zero);
            view.showCount("Not recorded", "Pending");
            return;
        }
        view.showRegisterStatus("Status: OPEN (" + selectedDate + ")", true);
        view.showTotals(Formatting.money(record.getOpeningCash()), Formatting.money(record.getTotalExpenses()),
                Formatting.money(services.dailyCash().calculateExpectedCash(selectedDate)));
        refreshCount(record);
        int position = 1;
        for (CashExpense expense : record.getExpenses()) {
            view.addExpenseRow(position++, expense.getDescription(), Formatting.decimal(expense.getAmount()));
        }
    }

    private void refreshCount(DailyCashRecord record) {
        if (!record.isCashCountRecorded()) {
            view.showCount("Pending", "Pending");
            return;
        }
        double difference = services.dailyCash().calculateDifference(record.getDate());
        String status = difference == 0 ? "Balanced" : difference > 0 ? "Surplus" : "Shortage";
        view.showCount(Formatting.money(record.getCountedCash()), Formatting.money(difference) + " (" + status + ")");
    }

    public void openCash() {
        if (actionOpenCash()) {
            view.clearOpening();
            refresh();
        }
    }

    private boolean actionOpenCash() {
        LocalDate selectedDate = Validation.parseDate(view.date());
        if (!Validation.isValidDate(selectedDate)) {
            dialogs.warn(view, "Enter a valid date (YYYY-MM-DD).");
            return false;
        }
        try {
            double amount = Double.parseDouble(view.openingCash().trim());
            if (!dialogs.confirm(view, "Open the register for " + selectedDate + " with " + Formatting.money(amount) + "?")) {
                return false;
            }
            services.dailyCash().openCash(selectedDate, amount);
            dialogs.info(view, "Register opened for " + selectedDate + ".");
            return true;
        } catch (NumberFormatException exception) {
            dialogs.warn(view, "Enter a valid opening balance.");
        } catch (DataAccessException exception) {
            dialogs.databaseError(view, exception);
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            dialogs.warn(view, exception.getMessage());
        }
        return false;
    }

    public void addExpense() {
        LocalDate selectedDate = Validation.parseDate(view.date());
        if (!Validation.isValidDate(selectedDate)) {
            dialogs.warn(view, "Enter a valid date (YYYY-MM-DD).");
            return;
        }
        if (!Validation.isText(view.description())) {
            dialogs.warn(view, "Enter an expense description.");
            return;
        }
        try {
            double amount = Double.parseDouble(view.expenseAmount().trim());
            if (!dialogs.confirm(view, "Record an expense of " + Formatting.money(amount) + " on " + selectedDate + "?")) {
                return;
            }
            services.dailyCash().addExpense(selectedDate, view.description(), amount);
            dialogs.info(view, "Expense recorded.");
            view.clearExpense();
            refresh();
        } catch (NumberFormatException exception) {
            dialogs.warn(view, "Enter a valid expense amount.");
        } catch (DataAccessException exception) {
            dialogs.databaseError(view, exception);
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            dialogs.warn(view, exception.getMessage());
        }
    }

    public void recordCount() {
        LocalDate selectedDate = Validation.parseDate(view.date());
        if (!Validation.isValidDate(selectedDate)) {
            dialogs.warn(view, "Enter a valid date (YYYY-MM-DD).");
            return;
        }
        try {
            double amount = Double.parseDouble(view.countedCash().trim());
            if (!dialogs.confirm(view, "Record a cash count of " + Formatting.money(amount) + " for " + selectedDate + "?")) {
                return;
            }
            services.dailyCash().recordCount(selectedDate, amount);
            dialogs.info(view, "Cash count saved.");
            view.clearCount();
            refresh();
        } catch (NumberFormatException exception) {
            dialogs.warn(view, "Enter a valid cash count.");
        } catch (DataAccessException exception) {
            dialogs.databaseError(view, exception);
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            dialogs.warn(view, exception.getMessage());
        }
    }
}
