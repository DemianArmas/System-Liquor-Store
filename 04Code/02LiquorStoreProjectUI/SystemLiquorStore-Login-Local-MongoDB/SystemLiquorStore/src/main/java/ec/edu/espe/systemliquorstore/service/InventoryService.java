package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.MovementSource;
import ec.edu.espe.systemliquorstore.model.MovementType;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.StockMovement;
import ec.edu.espe.systemliquorstore.model.StoreData;
import ec.edu.espe.systemliquorstore.persistence.OperationsRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class InventoryService {

    private final StoreData data;
    private final ProductService products;
    private final OperationsRepository operations;

    public InventoryService(StoreData data, ProductService products, OperationsRepository operations) {
        this.data = data;
        this.products = products;
        this.operations = operations;
    }

    public void registerProduct(Product product, LocalDate date) {
        if (product.getStock() == 0) {
            products.addProduct(product);
            return;
        }
        StockMovement initial = new StockMovement(nextId(), date, product.getProductCode(),
                MovementType.ENTRY.name(), product.getStock(), MovementSource.INITIAL.name(), 0);
        products.addProduct(product, initial);
        data.addMovement(initial);
    }

    public Product registerEntry(String productCode, int quantity, LocalDate date) {
        return register(productCode, MovementType.ENTRY.name(), quantity, date);
    }

    public Product registerExit(String productCode, int quantity, LocalDate date) {
        return register(productCode, MovementType.EXIT.name(), quantity, date);
    }

    private int nextId() {
        return Identifiers.nextAfter(data.getMovements().stream().mapToInt(StockMovement::getMovementId));
    }

    private Product register(String code, String type, int quantity, LocalDate date) {
        Product product = requireProduct(code);
        StockMovement movement = product.createStockMovement(nextId(), date, type, quantity);
        applyChange(product, null, movement);
        data.addMovement(movement);
        return product;
    }

    public StockMovement findMovement(int id) {
        return data.getMovements().stream().filter(movement -> movement.getMovementId() == id)
                .findFirst().orElseThrow(() -> new BusinessRuleException("Movement not found."));
    }

    public void updateMovement(int id, LocalDate date, String type, int quantity) {
        StockMovement previous = findMovement(id);
        StockMovement replacement = new StockMovement(id, date, previous.getProductCode(), type, quantity);
        applyChange(requireProduct(previous.getProductCode()), previous, replacement);
        data.replaceMovement(previous, replacement);
    }

    public void deleteMovement(int id) {
        StockMovement previous = findMovement(id);
        applyChange(requireProduct(previous.getProductCode()), previous, null);
        data.removeMovement(previous);
    }

    private int units(StockMovement movement) {
        if (movement == null) {
            return 0;
        }
        return movement.movementType() == MovementType.ENTRY ? movement.getQuantity() : -movement.getQuantity();
    }

    private void applyChange(Product product, StockMovement previous, StockMovement next) {
        if (previous != null && !previous.isManual()) {
            throw new BusinessRuleException("Only manual movements can be edited or deleted.");
        }
        long stock = (long) product.getStock() - units(previous) + units(next);
        if (stock < 0 || stock > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("The change would leave an invalid stock quantity.");
        }
        if (operations != null) {
            operations.saveMovement(product, (int) stock, previous, next);
        }
        int difference = (int) stock - product.getStock();
        if (difference > 0) {
            product.increaseStock(difference);
        } else if (difference < 0) {
            product.decreaseStock(-difference);
        }
    }

    public List<StockMovement> getMovements() {
        return List.copyOf(data.getMovements());
    }

    public List<Product> getLowStockProducts() {
        return data.getProducts().stream()
                .filter(Product::isLowStock)
                .collect(Collectors.toList());
    }

    private Product requireProduct(String productCode) {
        Product product = products.findProduct(productCode);
        if (product == null) {
            throw new BusinessRuleException("Product not found.");
        }
        return product;
    }
}
