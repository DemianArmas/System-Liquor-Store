package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.*;
import ec.edu.espe.systemliquorstore.persistence.ProductRepository;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ProductService {
    private final StoreData data;
    private final ProductRepository productRepository;

    public ProductService(StoreData data) {
        this(data, null);
    }

    public ProductService(StoreData data, ProductRepository productRepository) {
        this.data = Objects.requireNonNull(data);
        this.productRepository = productRepository;
    }

    public List<Product> getProducts() {
        return new ArrayList<>(data.getProducts());
    }

    public Product findProduct(String code) {
        for (Product product : data.getProducts()) {
            if (code != null && product.getProductCode().equalsIgnoreCase(code.trim())) {
                return product;
            }
        }
        return null;
    }

    public void addProduct(Product product) {
        addProduct(product, null);
    }

    void addProduct(Product product, StockMovement initial) {
        if (product == null || !product.isValid()) {
            throw new IllegalArgumentException("Check the product details.");
        }
        if (findProduct(product.getProductCode()) != null) {
            throw new BusinessRuleException("Product code already exists.");
        }
        if (productRepository != null) {
            productRepository.insert(product, initial);
        }
        data.addProduct(product);
    }

    public void updateProduct(String code, String name, double cost, double price, int minimumStock) {
        Product product = findProduct(code);
        if (product == null) {
            throw new BusinessRuleException("Product not found.");
        }
        Product checked = new Product(code, name, cost, price, product.getStock(), minimumStock);
        if (productRepository != null) {
            productRepository.update(checked);
        }
        product.setName(checked.getName());
        product.updatePrices(cost, price);
        product.setMinimumStock(minimumStock);
    }

    public void deleteProduct(String code) {
        Product product = findProduct(code);
        if (product == null) {
            throw new BusinessRuleException("Product not found.");
        }
        for (Sale sale : data.getSales()) {
            if (sale.getProductQuantity(product.getProductCode()) > 0) {
                throw new BusinessRuleException("Cannot delete a product referenced by sales.");
            }
        }
        for (PurchaseOrder order : data.getOrders()) {
            for (PurchaseOrderItem item : order.getItems()) {
                if (item.getProductCode().equals(product.getProductCode())) {
                    throw new BusinessRuleException("Cannot delete a product referenced by orders.");
                }
            }
        }
        if (productRepository != null) {
            productRepository.delete(code);
        }
        data.removeProduct(product);
    }

    public String nextCode() {
        return data.getProducts().stream()
                .map(Product::getProductCode)
                .filter(code -> code.matches("[0-9]+"))
                .map(BigInteger::new)
                .max(BigInteger::compareTo)
                .orElse(BigInteger.ZERO).add(BigInteger.ONE).toString();
    }
}
