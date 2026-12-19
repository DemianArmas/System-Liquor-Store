package ec.edu.espe.systemliquorstore.model;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PurchaseOrder {
    private int orderId;
    private int supplierId;
    private LocalDate orderDate;
    private OrderStatus status;
    private LocalDate receivedDate;
    private List<PurchaseOrderItem> items;

    public PurchaseOrder(int orderId, int supplierId, LocalDate orderDate) {
        if (orderId <= 0 || supplierId <= 0 || !Validation.isValidDate(orderDate)) {
            throw new IllegalArgumentException("Check the order ID, supplier and date.");
        }
        this.orderId = orderId;
        this.supplierId = supplierId;
        this.orderDate = orderDate;
        status = OrderStatus.PENDING;
        items = new ArrayList<>();
    }

    public PurchaseOrderItem addProduct(Product product, int quantity) {
        if (!isPending()) {
            throw new BusinessRuleException("Received orders cannot be edited.");
        }
        if (product == null || !product.isValid()) {
            throw new IllegalArgumentException("Select a valid product.");
        }
        PurchaseOrderItem item = new PurchaseOrderItem(product.getProductCode(), quantity);
        items.add(item);
        return item;
    }

    public void validateReceipt(LocalDate date) {
        if (!isPending()) {
            throw new BusinessRuleException("This order was already received.");
        }
        if (!isValid()) {
            throw new BusinessRuleException("Add at least one valid order line.");
        }
        if (!Validation.isValidDate(date) || date.isBefore(orderDate)) {
            throw new IllegalArgumentException("The receipt date cannot precede the order.");
        }
    }

    public void receive(LocalDate date) {
        validateReceipt(date);
        receivedDate = date;
        status = OrderStatus.RECEIVED;
    }

    public boolean isPending() {
        return status == OrderStatus.PENDING;
    }

    public boolean isValid() {
        if (orderId <= 0 || supplierId <= 0 || !Validation.isValidDate(orderDate)
                || items == null || items.isEmpty()) {
            return false;
        }
        if (status == OrderStatus.PENDING) {
            if (receivedDate != null) {
                return false;
            }
        } else if (status == OrderStatus.RECEIVED) {
            if (!Validation.isValidDate(receivedDate) || receivedDate.compareTo(orderDate) < 0) {
                return false;
            }
        } else {
            return false;
        }
        for (PurchaseOrderItem item : items) {
            if (item == null || !item.isValid()) {
                return false;
            }
        }
        return true;
    }

    public int getOrderId() {
        return orderId;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public String getStatus() {
        return status().name();
    }

    public OrderStatus status() {
        return status;
    }

    public LocalDate getReceivedDate() {
        return receivedDate;
    }

    public List<PurchaseOrderItem> getItems() {
        return new ArrayList<>(items);
    }

    public static PurchaseOrder restore(int id, int supplierId, LocalDate date,
            List<PurchaseOrderItem> items, String status, LocalDate receivedDate) {
        PurchaseOrder order = new PurchaseOrder(id, supplierId, date);
        order.items = new ArrayList<>(items);
        order.status = OrderStatus.parse(status);
        order.receivedDate = receivedDate;
        if (status == null || !order.isValid()) {
            throw new IllegalArgumentException("Invalid purchase order " + id);
        }
        return order;
    }
}
