package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.PurchaseOrder;
import ec.edu.espe.systemliquorstore.model.PurchaseOrderItem;
import ec.edu.espe.systemliquorstore.model.StoreData;
import ec.edu.espe.systemliquorstore.model.Supplier;
import ec.edu.espe.systemliquorstore.persistence.OperationsRepository;
import java.time.LocalDate;
import java.util.List;

public class PurchaseOrderService {
    private final StoreData data;
    private final ProductService products;
    private final OperationsRepository operations;
    private final SupplierService suppliers;

    public PurchaseOrderService(StoreData data, ProductService products, SupplierService suppliers,
            OperationsRepository operations) {
        this.data = data;
        this.products = products;
        this.operations = operations;
        this.suppliers = suppliers;
    }

    public PurchaseOrder registerOrder(int supplierId, LocalDate date, List<PurchaseOrderItem> items) {
        PurchaseOrder order = buildOrder(nextOrderId(), supplierId, date, items);
        if (operations != null) {
            operations.insertOrder(order);
        }
        data.addOrder(order);
        return order;
    }

    private PurchaseOrder buildOrder(int id, int supplierId, LocalDate date, List<PurchaseOrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new BusinessRuleException("An order requires at least one product.");
        }
        PurchaseOrder order = requireSupplier(supplierId).createPurchaseOrder(id, date);
        for (PurchaseOrderItem item : items) {
            order.addProduct(products.findProduct(item.getProductCode()), item.getQuantity());
        }
        return order;
    }

    private PurchaseOrder pendingOrder(int id) {
        PurchaseOrder order = requireOrder(id);
        if (!order.isPending()) {
            throw new BusinessRuleException("Only pending orders can be changed.");
        }
        return order;
    }

    public PurchaseOrder updateOrder(int id, int supplierId, LocalDate date, List<PurchaseOrderItem> items) {
        PurchaseOrder previous = pendingOrder(id);
        PurchaseOrder order = buildOrder(id, supplierId, date, items);
        if (operations != null) {
            operations.updateOrder(previous, order);
        }
        data.replaceOrder(previous, order);
        return order;
    }

    public void deleteOrder(int id) {
        PurchaseOrder order = pendingOrder(id);
        if (operations != null) {
            operations.deleteOrder(order);
        }
        data.removeOrder(order);
    }

    public void receiveOrder(int orderId, LocalDate date) {
        PurchaseOrder order = pendingOrder(orderId);
        order.validateReceipt(date);
        InventoryPosting posting = InventoryPosting.receipt(data, order, date);
        if (operations != null) {
            operations.receiveOrder(order, date, posting.products(), posting.movements());
        }
        order.receive(date);
        posting.apply(data);
    }

    public double lineCost(PurchaseOrderItem item) {
        Product product = products.findProduct(item.getProductCode());
        return product == null ? 0 : product.getPurchaseCost() * item.getQuantity();
    }

    public double totalCost(List<PurchaseOrderItem> items) {
        return items.stream().mapToDouble(this::lineCost).sum();
    }

    public PurchaseOrder findOrder(int orderId) {
        return data.getOrders().stream()
                .filter(order -> order.getOrderId() == orderId)
                .findFirst()
                .orElse(null);
    }

    public List<PurchaseOrder> getOrders() {
        return List.copyOf(data.getOrders());
    }

    private int nextOrderId() {
        return Identifiers.nextAfter(data.getOrders().stream().mapToInt(PurchaseOrder::getOrderId));
    }

    private Supplier requireSupplier(int supplierId) {
        Supplier supplier = suppliers.findSupplier(supplierId);
        if (supplier == null) {
            throw new BusinessRuleException("Supplier not found.");
        }
        return supplier;
    }

    private PurchaseOrder requireOrder(int orderId) {
        return data.getOrders().stream()
                .filter(order -> order.getOrderId() == orderId)
                .findFirst()
                .orElseThrow(() -> new BusinessRuleException("Order not found."));
    }
}
