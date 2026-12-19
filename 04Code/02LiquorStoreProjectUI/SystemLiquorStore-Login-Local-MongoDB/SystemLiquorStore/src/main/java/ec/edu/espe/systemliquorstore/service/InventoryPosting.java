package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.*;
import java.time.LocalDate;
import java.util.*;

final class InventoryPosting {
    private final Map<String, Integer> quantities = new LinkedHashMap<>();
    private final List<Product> products = new ArrayList<>();
    private final List<StockMovement> changes = new ArrayList<>();

    static InventoryPosting sale(StoreData data, Sale sale, boolean reversal) {
        InventoryPosting posting = new InventoryPosting();
        for (SaleItem item : sale.getItems()) {
            posting.add(item.getProductCode(), item.getQuantity());
        }
        posting.prepare(data, reversal ? LocalDate.now() : sale.getDate(),
                reversal ? MovementSource.SALE_REVERSAL : MovementSource.SALE, sale.getSaleId());
        return posting;
    }

    static InventoryPosting receipt(StoreData data, PurchaseOrder order, LocalDate date) {
        InventoryPosting posting = new InventoryPosting();
        for (PurchaseOrderItem item : order.getItems()) {
            posting.add(item.getProductCode(), item.getQuantity());
        }
        posting.prepare(data, date, MovementSource.ORDER, order.getOrderId());
        return posting;
    }

    private void add(String code, int quantity) {
        try {
            quantities.merge(code, quantity, Math::addExact);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Quantity exceeds the limit for " + code + ".", exception);
        }
    }

    private void prepare(StoreData data, LocalDate date, MovementSource source, int sourceId) {
        Map<String, Product> inventory = new HashMap<>();
        for (Product product : data.getProducts()) {
            if (product == null || !product.isValid() || inventory.put(product.getProductCode(), product) != null) {
                throw new IllegalArgumentException("Invalid or duplicate inventory product.");
            }
        }
        int lastId = lastMovementId(data.getMovements());
        if ((long) lastId + quantities.size() > Integer.MAX_VALUE) {
            throw new BusinessRuleException("No movement IDs available.");
        }
        MovementType type = source == MovementSource.SALE ? MovementType.EXIT : MovementType.ENTRY;
        for (var line : quantities.entrySet()) {
            Product product = inventory.get(line.getKey());
            if (product == null) {
                throw new IllegalArgumentException("Missing product " + line.getKey() + ".");
            }
            int quantity = line.getValue();
            if (type == MovementType.EXIT && product.getStock() < quantity) {
                throw new BusinessRuleException("Insufficient stock for " + product.getName() + ".");
            }
            if (type == MovementType.ENTRY && (long) product.getStock() + quantity > Integer.MAX_VALUE) {
                throw new IllegalArgumentException("Stock exceeds the limit for " + product.getName() + ".");
            }
            products.add(product);
            changes.add(new StockMovement(++lastId, date, line.getKey(), type.name(), quantity, source.name(), sourceId));
        }
    }

    private int lastMovementId(List<StockMovement> history) {
        Set<Integer> ids = new HashSet<>();
        int maximum = 0;
        for (StockMovement movement : history) {
            if (movement == null || !movement.isValid() || !ids.add(movement.getMovementId())) {
                throw new IllegalArgumentException("Invalid or duplicate movement.");
            }
            maximum = Math.max(maximum, movement.getMovementId());
        }
        return maximum;
    }

    List<Product> products() {
        return List.copyOf(products);
    }

    List<StockMovement> movements() {
        return List.copyOf(changes);
    }

    void apply(StoreData data) {
        for (int index = 0; index < changes.size(); index++) {
            StockMovement change = changes.get(index);
            Product product = products.get(index);
            if (change.movementType() == MovementType.ENTRY) {
                product.increaseStock(change.getQuantity());
            } else {
                product.decreaseStock(change.getQuantity());
            }
            data.addMovement(change);
        }
    }
}
