package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.exception.DataAccessException;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.PurchaseOrder;
import ec.edu.espe.systemliquorstore.model.PurchaseOrderItem;
import ec.edu.espe.systemliquorstore.model.Supplier;
import ec.edu.espe.systemliquorstore.port.Navigator;
import ec.edu.espe.systemliquorstore.port.PurchaseOrderView;
import ec.edu.espe.systemliquorstore.port.Screen;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.util.Formatting;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class PurchaseOrderFrameController extends ScreenController {

    private PurchaseOrderView view;
    private Integer editingOrderId;
    private final List<PurchaseOrderItem> draftItems = new ArrayList<>();

    public PurchaseOrderFrameController() {
        this(ApplicationServices.inMemory());
    }

    public PurchaseOrderFrameController(ApplicationServices services) {
        this(services, ApplicationController.navigator());
    }

    public PurchaseOrderFrameController(ApplicationServices services, Navigator navigator) {
        super(services, navigator);
    }

    public void initialize(PurchaseOrderView view) {
        this.view = view;
        view.setOrderDate(Formatting.today());
        view.setReceiveDate(Formatting.today());
        view.clearOptions();
        for (Supplier supplier : services.suppliers().getSuppliers()) {
            view.addSupplier(supplierLabel(supplier));
        }
        for (Product product : services.products().getProducts()) {
            view.addProduct(product.getProductCode() + " - " + product.getName()
                    + " (Cost: " + Formatting.decimal(product.getPurchaseCost()) + ")");
        }
        refreshDraftTable();
        refreshOrdersTable();
    }

    public void returnToMenu() {
        returnToMenu(view);
    }

    private void refreshDraftTable() {
        view.clearDraftRows();
        for (PurchaseOrderItem item : draftItems) {
            Product product = services.products().findProduct(item.getProductCode());
            String name = product == null ? item.getProductCode() : product.getName();
            double cost = product == null ? 0 : product.getPurchaseCost();
            view.addDraftRow(item.getProductCode(), name, item.getQuantity(),
                    Formatting.decimal(cost), Formatting.decimal(services.purchaseOrders().lineCost(item)));
        }
        view.showDraftTotal(Formatting.money(services.purchaseOrders().totalCost(draftItems)));
    }

    private void refreshOrdersTable() {
        view.clearOrders();
        for (PurchaseOrder order : services.purchaseOrders().getOrders()) {
            Supplier supplier = services.suppliers().findSupplier(order.getSupplierId());
            String name = supplier == null ? String.valueOf(order.getSupplierId()) : supplier.getName();
            view.addOrderRow(order.getOrderId(), order.getOrderDate(), name, order.getItems().size(),
                    Formatting.decimal(services.purchaseOrders().totalCost(order.getItems())), order.getStatus(), order.getReceivedDate());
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
        editingOrderId = null;
        view.endEdit();
        view.clearQuantity();
        view.setOrderDate(Formatting.today());
        refreshDraftTable();
    }

    public void registerOrderForm() {
        if (registerOrder(view, view.selectedSupplierId(), Validation.parseDate(view.orderDate()))) {
            refreshOrdersTable();
        }
    }

    public void receiveOrderForm() {
        Integer id = view.selectedOrderId();
        if (editingOrderId != null && editingOrderId.equals(id)) {
            dialogs.warn(view, "Save or cancel your changes before receiving this order.");
            return;
        }
        if (receiveOrder(view, id, Validation.parseDate(view.receiveDate()))) {
            refreshOrdersTable();
        }
    }

    public boolean addDraftItem(Screen parent, String code, String quantityText) {
        if (code == null) {
            dialogs.warn(parent, "Select a product.");
            return false;
        }
        try {
            draftItems.add(new PurchaseOrderItem(code, Integer.parseInt(quantityText.trim())));
            return true;
        } catch (NumberFormatException exception) {
            dialogs.warn(parent, "Enter a positive whole number.");
        } catch (IllegalArgumentException exception) {
            dialogs.warn(parent, exception.getMessage());
        }
        return false;
    }

    public boolean removeDraftItem(Screen parent, int row) {
        if (row < 0 || row >= draftItems.size()) {
            dialogs.warn(parent, "Select a draft item to remove.");
            return false;
        }
        draftItems.remove(row);
        return true;
    }

    public void clearDraft() {
        draftItems.clear();
    }

    public boolean registerOrder(Screen parent, Integer supplierId, LocalDate date) {
        if (supplierId == null) {
            dialogs.warn(parent, "Select a registered supplier.");
            return false;
        }
        if (!Validation.isValidDate(date)) {
            dialogs.warn(parent, "Enter a valid order date (YYYY-MM-DD).");
            return false;
        }
        if (draftItems.isEmpty()) {
            dialogs.warn(parent, "Add at least one product to the order.");
            return false;
        }
        String action = editingOrderId == null ? "Register order" : "Save order #" + editingOrderId;
        if (!dialogs.confirm(parent, action + " with " + draftItems.size() + " line(s)?")) {
            return false;
        }
        try {
            PurchaseOrder saved = editingOrderId == null
                    ? services.purchaseOrders().registerOrder(supplierId, date, draftItems)
                    : services.purchaseOrders().updateOrder(editingOrderId, supplierId, date, draftItems);
            clearDraftForm();
            dialogs.info(parent, "Pending order #" + saved.getOrderId() + " saved.");
            return true;
        } catch (DataAccessException exception) {
            dialogs.databaseError(view, exception);
            return false;
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            dialogs.warn(parent, exception.getMessage());
            return false;
        }
    }

    public boolean receiveOrder(Screen parent, Integer orderId, LocalDate date) {
        if (orderId == null) {
            dialogs.warn(parent, "Select an order from the table.");
            return false;
        }
        if (!Validation.isValidDate(date)) {
            dialogs.warn(parent, "Enter a valid receipt date (YYYY-MM-DD).");
            return false;
        }
        if (!dialogs.confirm(parent, "Receive order #" + orderId + " and increase stock?")) {
            return false;
        }
        try {
            services.purchaseOrders().receiveOrder(orderId, date);
            dialogs.info(parent, "Order #" + orderId + " received and stock updated.");
            return true;
        } catch (DataAccessException exception) {
            dialogs.databaseError(view, exception);
            return false;
        } catch (IllegalArgumentException | BusinessRuleException exception) {
            dialogs.warn(parent, exception.getMessage());
            return false;
        }
    }

    private PurchaseOrder selectedOrder(boolean pendingOnly) {
        Integer id = view.selectedOrderId();
        PurchaseOrder order = id == null ? null : services.purchaseOrders().findOrder(id);
        if (order == null) {
            dialogs.warn(view, "Select an order first.");
            return null;
        }
        if (pendingOnly && !order.isPending()) {
            dialogs.warn(view, "Received orders cannot be edited or deleted.");
            return null;
        }
        return order;
    }

    public void showItems() {
        PurchaseOrder order = selectedOrder(false);
        if (order == null) {
            return;
        }
        List<Object[]> rows = new ArrayList<>();
        for (PurchaseOrderItem item : order.getItems()) {
            Product product = services.products().findProduct(item.getProductCode());
            rows.add(new Object[]{item.getProductCode(), product == null ? "Unavailable" : product.getName(),
                    item.getQuantity()});
        }
        view.showItems("Order #" + order.getOrderId() + " - Items", rows);
    }

    public void editOrder() {
        PurchaseOrder order = selectedOrder(true);
        if (order == null || (!draftItems.isEmpty() && !dialogs.confirm(view, "Replace the current draft?"))) {
            return;
        }
        Supplier supplier = services.suppliers().findSupplier(order.getSupplierId());
        if (supplier == null) {
            dialogs.warn(view, "The order supplier is unavailable.");
            return;
        }
        editingOrderId = order.getOrderId();
        draftItems.clear();
        draftItems.addAll(order.getItems());
        view.clearQuantity();
        view.editOrder(supplierLabel(supplier), order.getOrderDate().toString(), "Save order #" + editingOrderId);
        refreshDraftTable();
    }

    public void deleteOrder() {
        PurchaseOrder order = selectedOrder(true);
        if (order == null || !dialogs.confirm(view, "Delete pending order #" + order.getOrderId() + "?")) {
            return;
        }
        dialogs.runAction(view, () -> {
            services.purchaseOrders().deleteOrder(order.getOrderId());
            if (Integer.valueOf(order.getOrderId()).equals(editingOrderId)) {
                clearDraftForm();
            }
            refreshOrdersTable();
        });
    }

    private String supplierLabel(Supplier supplier) {
        return supplier.getSupplierId() + " - " + supplier.getName();
    }
}
