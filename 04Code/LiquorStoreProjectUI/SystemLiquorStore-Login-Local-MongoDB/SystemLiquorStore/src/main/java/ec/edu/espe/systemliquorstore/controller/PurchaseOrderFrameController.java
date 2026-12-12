package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.PurchaseOrder;
import ec.edu.espe.systemliquorstore.model.PurchaseOrderItem;
import ec.edu.espe.systemliquorstore.model.Supplier;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.ui.ViewDialogs;
import ec.edu.espe.systemliquorstore.util.Formatting;
import ec.edu.espe.systemliquorstore.util.Validation;
import ec.edu.espe.systemliquorstore.view.PurchaseOrderFrame;
import java.awt.Component;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class PurchaseOrderFrameController {

    private final ApplicationServices services;
    private final StoreController store;
    private PurchaseOrderFrame view;
    private final List<PurchaseOrderItem> draftItems = new ArrayList<>();

    public PurchaseOrderFrameController() {
        this(ApplicationServices.inMemory());
    }

    public PurchaseOrderFrameController(ApplicationServices services) {
        this.services = services;
        this.store = new StoreController(services);
    }

    public void initialize(PurchaseOrderFrame view) {
        this.view = view;
        view.setOrderDate(Formatting.today());
        view.setReceiveDate(Formatting.today());
        view.showSuppliers(store.getSuppliers());
        view.showProducts(store.getProducts());
        refreshDraftTable();
        refreshOrdersTable();
    }

    public void returnToMenu() {
        new MainMenuController(services).returnToMenu(view);
    }

    private void refreshDraftTable() {
        view.clearDraftRows();
        for (PurchaseOrderItem item : draftItems) {
            Product product = store.findProduct(item.getProductCode());
            String name = product == null ? item.getProductCode() : product.getName();
            double cost = product == null ? 0 : product.getPurchaseCost();
            view.addDraftRow(item, name, cost, cost * item.getQuantity());
        }
        view.showDraftTotal(calculateTotal(draftItems));
    }

    private void refreshOrdersTable() {
        view.clearOrders();
        for (PurchaseOrder order : store.getOrders()) {
            Supplier supplier = store.findSupplier(order.getSupplierId());
            String name = supplier == null ? String.valueOf(order.getSupplierId()) : supplier.getName();
            view.addOrderRow(order, name, calculateTotal(order.getItems()));
        }
    }

    public void addItem() {
        if (addDraftItem(view, view.selectedProductCode(), view.quantity())) {
            view.clearQuantity();
            refreshDraftTable();
        }
    }

    public void removeItem() {
        if (removeDraftItem(view, view.selectedDraftRow())) {
            refreshDraftTable();
        }
    }

    public void clearDraftForm() {
        clearDraft();
        view.clearQuantity();
        view.setOrderDate(Formatting.today());
        refreshDraftTable();
    }

    public void registerOrderForm() {
        if (registerOrder(view, view.selectedSupplierId(), Validation.parseDate(view.orderDate()))) {
            view.clearQuantity();
            view.setOrderDate(Formatting.today());
            refreshDraftTable();
            refreshOrdersTable();
        }
    }

    public void receiveOrderForm() {
        Integer id = view.selectedOrderId();
        if (receiveOrder(view, id, Validation.parseDate(view.receiveDate()))) {
            refreshOrdersTable();
        }
    }

    private double calculateTotal(List<PurchaseOrderItem> items) {
        double total = 0.0;
        for (PurchaseOrderItem item : items) {
            Product product = store.findProduct(item.getProductCode());
            if (product != null) {
                total += product.getPurchaseCost() * item.getQuantity();
            }
        }
        return total;
    }

    public boolean addDraftItem(Component parent, String code, String quantityText) {
        if (code == null) {
            ViewDialogs.warn(parent, "Seleccione un producto.");
            return false;
        }
        try {
            draftItems.add(new PurchaseOrderItem(code, Integer.parseInt(quantityText.trim())));
            return true;
        } catch (NumberFormatException exception) {
            ViewDialogs.warn(parent, "La cantidad debe ser un número entero positivo.");
        } catch (IllegalArgumentException exception) {
            ViewDialogs.warn(parent, exception.getMessage());
        }
        return false;
    }

    public boolean removeDraftItem(Component parent, int row) {
        if (row < 0 || row >= draftItems.size()) {
            ViewDialogs.warn(parent, "Seleccione un ítem del borrador para quitar.");
            return false;
        }
        draftItems.remove(row);
        return true;
    }

    public void clearDraft() {
        draftItems.clear();
    }

    public boolean registerOrder(Component parent, Integer supplierId, LocalDate date) {
        if (supplierId == null) {
            ViewDialogs.warn(parent, "Seleccione un proveedor registrado.");
            return false;
        }
        if (!Validation.isValidDate(date)) {
            ViewDialogs.warn(parent, "Ingrese una fecha de pedido válida (YYYY-MM-DD).");
            return false;
        }
        if (draftItems.isEmpty()) {
            ViewDialogs.warn(parent, "Agregue al menos un producto al pedido.");
            return false;
        }
        if (!ViewDialogs.confirm(parent, "¿Registrar pedido con " + draftItems.size() + " línea(s)?")) {
            return false;
        }
        try {
            PurchaseOrder created = store.registerOrder(supplierId, date, new ArrayList<>(draftItems));
            draftItems.clear();
            ViewDialogs.info(parent, "Pedido #" + created.getOrderId() + " registrado en estado PENDIENTE.");
            return true;
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(parent, exception.getMessage());
            return false;
        }
    }

    public boolean receiveOrder(Component parent, Integer orderId, LocalDate date) {
        if (orderId == null) {
            ViewDialogs.warn(parent, "Seleccione un pedido de la tabla inferior.");
            return false;
        }
        if (!Validation.isValidDate(date)) {
            ViewDialogs.warn(parent, "Ingrese una fecha de recepción válida (YYYY-MM-DD).");
            return false;
        }
        if (!ViewDialogs.confirm(parent, "¿Confirmar recepción del pedido #" + orderId + " e ingresar stock?")) {
            return false;
        }
        try {
            store.receiveOrder(orderId, date);
            ViewDialogs.info(parent, "Pedido #" + orderId + " recibido e inventario actualizado.");
            return true;
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            ViewDialogs.warn(parent, exception.getMessage());
            return false;
        }
    }
}
