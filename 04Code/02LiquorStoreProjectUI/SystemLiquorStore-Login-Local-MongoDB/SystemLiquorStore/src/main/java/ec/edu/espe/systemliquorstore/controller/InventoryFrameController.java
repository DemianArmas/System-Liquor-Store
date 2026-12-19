package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.exception.DataAccessException;
import ec.edu.espe.systemliquorstore.model.MovementType;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.StockMovement;
import ec.edu.espe.systemliquorstore.port.InventoryView;
import ec.edu.espe.systemliquorstore.port.Navigator;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Formatting;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;

public final class InventoryFrameController extends ScreenController {

    private InventoryView view;

    public InventoryFrameController() {
        this(ApplicationServices.inMemory());
    }

    public InventoryFrameController(ApplicationServices services) {
        this(services, ApplicationController.navigator());
    }

    public InventoryFrameController(ApplicationServices services, Navigator navigator) {
        super(services, navigator);
    }

    public void initialize(InventoryView view) {
        this.view = view;
        view.setDate(Formatting.today());
        refresh();
    }

    public void returnToMenu() {
        returnToMenu(view);
    }

    public void refresh() {
        String previousCode = view.selectedCode();
        view.clearInventory();
        for (Product product : services.products().getProducts()) {
            String label = product.getProductCode() + " - " + product.getName()
                    + " (Stock: " + product.getStock() + ")";
            view.addProduct(label);
            if (product.getProductCode().equalsIgnoreCase(previousCode)) {
                view.selectProduct(label);
            }
        }
        refreshStockAlerts();
        for (StockMovement movement : services.inventory().getMovements()) {
            Product product = services.products().findProduct(movement.getProductCode());
            String name = product == null ? movement.getProductCode() : product.getName();
            String type = movement.movementType() == MovementType.ENTRY ? "Entry" : "Exit";
            view.addMovement(movement.getMovementId(), movement.getDate(), movement.getProductCode(),
                    name, type, movement.getQuantity(), movement.getSource());
        }
    }

    private void refreshStockAlerts() {
        var products = services.inventory().getLowStockProducts();
        for (Product product : products) {
            view.addLowStockRow(product.getProductCode(), product.getName(),
                    product.getStock(), product.getMinimumStock());
        }
        String status = products.isEmpty() ? "No alerts. All products are above minimum stock."
                : "Alert: " + products.size() + " product(s) at or below minimum stock.";
        view.showStockStatus(status, products.isEmpty());
    }

    public void registerEntry() {
        registerMovement(true);
    }

    public void registerExit() {
        registerMovement(false);
    }

    private void registerMovement(boolean entry) {
        String code = view.selectedCode();
        LocalDate movementDate = Validation.parseDate(view.date());
        if (code == null) {
            dialogs.warn(view, "Select a registered product.");
            return;
        }
        if (!Validation.isValidDate(movementDate)) {
            dialogs.warn(view, "Enter a valid date (YYYY-MM-DD).");
            return;
        }
        try {
            int quantity = Integer.parseInt(view.quantity().trim());
            String action = entry ? "entry" : "exit";
            if (!dialogs.confirm(view, "Record " + action + " of " + quantity + " units for " + code + "?")) {
                return;
            }
            Product updated = entry
                    ? services.inventory().registerEntry(code, quantity, movementDate)
                    : services.inventory().registerExit(code, quantity, movementDate);
            dialogs.info(view, "Movement recorded. New stock for " + updated.getName() + ": " + updated.getStock());
            view.clearQuantity();
            refresh();
        } catch (NumberFormatException exception) {
            dialogs.warn(view, "Enter a positive whole number.");
        } catch (DataAccessException exception) {
            dialogs.databaseError(view, exception);
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            dialogs.warn(view, exception.getMessage());
        }
    }

    public void editMovement() {
        changeMovement(false);
    }

    public void deleteMovement() {
        changeMovement(true);
    }

    private void changeMovement(boolean delete) {
        Integer id = view.selectedMovementId();
        if (id == null) {
            dialogs.warn(view, "Select a manual movement first.");
            return;
        }
        dialogs.runAction(view, () -> {
            StockMovement movement = services.inventory().findMovement(id);
            if (!movement.isManual()) {
                dialogs.warn(view, "Only manual movements can be edited or reversed.");
                return;
            }
            if (delete) {
                if (!dialogs.confirm(view, "Delete movement #" + id + " and reverse its stock change?")) {
                    return;
                }
                services.inventory().deleteMovement(id);
            } else {
                var edit = dialogs.editMovement(view, id, movement.getProductCode(),
                        movement.getDate().toString(), Integer.toString(movement.getQuantity()),
                        movement.getMovementType());
                if (edit == null) {
                    return;
                }
                services.inventory().updateMovement(id, Validation.parseDate(edit.date()),
                        edit.type(), Integer.parseInt(edit.value()));
            }
            refresh();
        });
    }
}
