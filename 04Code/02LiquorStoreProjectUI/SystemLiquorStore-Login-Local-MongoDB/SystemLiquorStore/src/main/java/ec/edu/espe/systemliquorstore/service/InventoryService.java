package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.StockMovement;
import ec.edu.espe.systemliquorstore.model.StoreData;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class InventoryService {
    private static final String ENTRY = "ENTRY";
    private static final String EXIT = "EXIT";

    private final StoreData data;
    private final StoreService storeService;

    public InventoryService(StoreData data, StoreService storeService) {
        this.data = data;
        this.storeService = storeService;
    }

    public void registerProduct(Product product, LocalDate date) {
        if (product.getStock() == 0) {
            storeService.addProduct(product);
            return;
        }
        StockMovement initialMovement = createMovement(product, date, ENTRY, product.getStock());
        storeService.addProduct(product);
        data.getMovements().add(initialMovement);
    }

    public Product registerEntry(String productCode, int quantity, LocalDate date) {
        Product product = requireProduct(productCode);
        StockMovement movement = createMovement(product, date, ENTRY, quantity);
        product.increaseStock(quantity);
        storeService.persistProduct(product);
        data.getMovements().add(movement);
        return product;
    }

    public Product registerExit(String productCode, int quantity, LocalDate date) {
        Product product = requireProduct(productCode);
        StockMovement movement = createMovement(product, date, EXIT, quantity);
        product.decreaseStock(quantity);
        storeService.persistProduct(product);
        data.getMovements().add(movement);
        return product;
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
        Product product = storeService.findProduct(productCode);
        if (product == null) {
            throw new BusinessRuleException("El producto no existe.");
        }
        return product;
    }

    private StockMovement createMovement(Product product, LocalDate date, String type, int quantity) {
        int movementId = Identifiers.nextAfter(
                data.getMovements().stream().mapToInt(StockMovement::getMovementId));
        return product.createStockMovement(movementId, date, type, quantity);
    }
}
