package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.DailyCashRecord;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.ui.ViewDialogs;
import ec.edu.espe.systemliquorstore.util.Formatting;
import ec.edu.espe.systemliquorstore.util.Validation;
import ec.edu.espe.systemliquorstore.view.DailyCashFrame;
import java.time.LocalDate;

public final class DailyCashFrameController {

    private final ApplicationServices services;
    private final StoreController store;
    private DailyCashFrame view;

    public DailyCashFrameController() {
        this(ApplicationServices.inMemory());
    }

    public DailyCashFrameController(ApplicationServices services) {
        this.services = services;
        this.store = new StoreController(services);
    }

    public void initialize(DailyCashFrame view) {
        this.view = view;
        view.setDate(Formatting.today());
        refresh();
    }

    public void returnToMenu() {
        new MainMenuController(services).returnToMenu(view);
    }

    public void refresh() {
        LocalDate selectedDate = Validation.parseDate(view.date());
        DailyCashRecord record = store.findCashByDate(selectedDate);
        double sales = store.cashSales(selectedDate);
        double payments = store.customerPayments(selectedDate);
        if (record == null) {
            view.showClosedCash(view.date().trim(), sales, payments);
            return;
        }
        double expected = store.expectedCash(selectedDate);
        Double difference = record.isCashCountRecorded() ? store.cashDifference(selectedDate) : null;
        view.showOpenCash(record, sales, payments, expected, difference);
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
            ViewDialogs.warn(view, "Ingrese una fecha válida (YYYY-MM-DD).");
            return false;
        }
        try {
            double amount = Double.parseDouble(view.openingCash().trim());
            if (!ViewDialogs.confirm(view, "¿Abrir caja para " + selectedDate + " con " + Formatting.money(amount) + "?")) {
                return false;
            }
            store.openCash(selectedDate, amount);
            ViewDialogs.info(view, "Caja abierta correctamente para la fecha " + selectedDate + ".");
            return true;
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(view, "Ingrese un monto inicial numérico válido.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(view, exception.getMessage());
        }
        return false;
    }

    public void addExpense() {
        LocalDate selectedDate = Validation.parseDate(view.date());
        if (!Validation.isValidDate(selectedDate)) {
            ViewDialogs.warn(view, "Ingrese una fecha válida (YYYY-MM-DD).");
            return;
        }
        if (!Validation.isText(view.description())) {
            ViewDialogs.warn(view, "La descripción del gasto es obligatoria.");
            return;
        }
        try {
            double amount = Double.parseDouble(view.expenseAmount().trim());
            if (!ViewDialogs.confirm(view, "¿Registrar gasto de " + Formatting.money(amount) + " en la caja del " + selectedDate + "?")) {
                return;
            }
            store.addExpense(selectedDate, view.description(), amount);
            ViewDialogs.info(view, "Gasto registrado correctamente.");
            view.clearExpense();
            refresh();
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(view, "Ingrese un monto numérico válido para el gasto.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(view, exception.getMessage());
        }
    }

    public void recordCount() {
        LocalDate selectedDate = Validation.parseDate(view.date());
        if (!Validation.isValidDate(selectedDate)) {
            ViewDialogs.warn(view, "Ingrese una fecha válida (YYYY-MM-DD).");
            return;
        }
        try {
            double amount = Double.parseDouble(view.countedCash().trim());
            if (!ViewDialogs.confirm(view, "¿Registrar conteo físico de " + Formatting.money(amount) + " para " + selectedDate + "?")) {
                return;
            }
            store.recordCashCount(selectedDate, amount);
            ViewDialogs.info(view, "Arqueo de caja registrado correctamente.");
            view.clearCount();
            refresh();
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(view, "Ingrese un monto numérico válido para el efectivo contado.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(view, exception.getMessage());
        }
    }
}
