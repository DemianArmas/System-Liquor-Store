package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.StockMovement;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.ui.ViewDialogs;
import ec.edu.espe.systemliquorstore.util.Formatting;
import ec.edu.espe.systemliquorstore.util.Validation;
import ec.edu.espe.systemliquorstore.view.InventoryFrame;
import java.time.LocalDate;

public final class InventoryFrameController {

    private final ApplicationServices services;
    private final StoreController store;
    private InventoryFrame view;

    public InventoryFrameController() {
        this(ApplicationServices.inMemory());
    }

    public InventoryFrameController(ApplicationServices services) {
        this.services = services;
        this.store = new StoreController(services);
    }

    public void initialize(InventoryFrame view) {
        this.view = view;
        view.setDate(Formatting.today());
        refresh();
    }

    public void returnToMenu() {
        new MainMenuController(services).returnToMenu(view);
    }

    public void refresh() {
        view.showProducts(store.getProducts());
        view.showLowStock(store.getLowStockProducts());
        view.clearMovements();
        for (StockMovement movement : store.getMovements()) {
            Product product = store.findProduct(movement.getProductCode());
            String name = product == null ? movement.getProductCode() : product.getName();
            view.addMovement(movement, name);
        }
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
            ViewDialogs.warn(view, "Seleccione un producto registrado.");
            return;
        }
        if (!Validation.isValidDate(movementDate)) {
            ViewDialogs.warn(view, "Ingrese una fecha válida (YYYY-MM-DD).");
            return;
        }
        try {
            int quantity = Integer.parseInt(view.quantity().trim());
            String action = entry ? "entrada" : "salida";
            if (!ViewDialogs.confirm(view, "¿Registrar " + action + " de " + quantity + " unidades para " + code + "?")) {
                return;
            }
            Product updated = entry
                    ? store.registerEntry(code, quantity, movementDate)
                    : store.registerExit(code, quantity, movementDate);
            ViewDialogs.info(view, "Movimiento registrado. Nuevo stock de " + updated.getName() + ": " + updated.getStock());
            view.clearQuantity();
            refresh();
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(view, "La cantidad debe ser un número entero positivo.");
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(view, exception.getMessage());
        }
    }
}
