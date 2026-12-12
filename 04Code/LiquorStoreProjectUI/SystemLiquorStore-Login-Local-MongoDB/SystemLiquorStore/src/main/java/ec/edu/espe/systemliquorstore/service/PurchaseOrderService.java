package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.PurchaseOrder;
import ec.edu.espe.systemliquorstore.model.PurchaseOrderItem;
import ec.edu.espe.systemliquorstore.model.StoreData;
import ec.edu.espe.systemliquorstore.model.Supplier;
import java.time.LocalDate;
import java.util.List;

public class PurchaseOrderService {
    private final StoreData data;
    private final StoreService storeService;

    public PurchaseOrderService(StoreData data, StoreService storeService) {
        this.data = data;
        this.storeService = storeService;
    }

    public PurchaseOrder registerOrder(int supplierId, LocalDate date, List<PurchaseOrderItem> items) {
        if (items.isEmpty()) {
            throw new BusinessRuleException("El pedido necesita al menos un producto.");
        }
        PurchaseOrder order = requireSupplier(supplierId).createPurchaseOrder(nextOrderId(), date);
        for (PurchaseOrderItem item : items) {
            order.addProduct(storeService.findProduct(item.getProductCode()), item.getQuantity());
        }
        data.getOrders().add(order);
        return order;
    }

    public void receiveOrder(int orderId, LocalDate date) {
        requireOrder(orderId).receive(data.getProducts(), data.getMovements(), date);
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
        Supplier supplier = storeService.findSupplier(supplierId);
        if (supplier == null) {
            throw new BusinessRuleException("El proveedor no existe.");
        }
        return supplier;
    }

    private PurchaseOrder requireOrder(int orderId) {
        return data.getOrders().stream()
                .filter(order -> order.getOrderId() == orderId)
                .findFirst()
                .orElseThrow(() -> new BusinessRuleException("El pedido no existe."));
    }
}
