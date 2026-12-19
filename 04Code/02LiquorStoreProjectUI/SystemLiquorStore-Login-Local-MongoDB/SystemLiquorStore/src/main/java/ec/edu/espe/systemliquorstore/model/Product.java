package ec.edu.espe.systemliquorstore.model;

import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public class Product {
    private String productCode;
    private String name;
    private double purchaseCost;
    private double sellingPrice;
    private int stock;
    private int minimumStock;

    public Product(String productCode, String name, double purchaseCost,
            double sellingPrice, int stock, int minimumStock) {
        this.productCode = productCode == null ? "" : productCode.trim().toUpperCase(Locale.ROOT);
        this.name = name == null ? "" : name.trim();
        this.purchaseCost = purchaseCost;
        this.sellingPrice = sellingPrice;
        this.stock = stock;
        this.minimumStock = minimumStock;
        if (!Validation.isText(this.productCode) || !Validation.isText(this.name)
                || !Validation.isMoney(this.purchaseCost) || this.purchaseCost < 0
                || !Validation.isMoney(this.sellingPrice) || this.sellingPrice <= 0
                || this.stock < 0 || this.minimumStock < 0) {
            throw new IllegalArgumentException("Check the product code, name, prices and quantities.");
        }
    }

    public void increaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Entry quantity must be positive.");
        }
        if ((long) stock + quantity > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("This entry exceeds the maximum stock.");
        }
        stock += quantity;
    }

    public void decreaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Exit quantity must be positive.");
        }
        if (quantity > stock) {
            throw new IllegalArgumentException("Insufficient stock for " + name + ".");
        }
        stock -= quantity;
    }

    public boolean isLowStock() {
        return stock <= minimumStock;
    }

    public void setMinimumStock(int value) {
        if (value < 0) {
            throw new IllegalArgumentException("Minimum stock cannot be negative.");
        }
        minimumStock = value;
    }

    public void updatePrices(double cost, double price) {
        if (!Validation.isMoney(cost) || cost < 0
                || !Validation.isMoney(price) || price <= 0) {
            throw new IllegalArgumentException("Enter a nonnegative cost and a positive price with up to two decimals.");
        }
        purchaseCost = cost;
        sellingPrice = price;
    }

    public StockMovement createStockMovement(int id, LocalDate date, String type, int quantity) {
        StockMovement movement = new StockMovement(id, date, productCode, type, quantity);
        if (movement.movementType() == MovementType.EXIT && quantity > stock) {
            throw new IllegalArgumentException("The quantity exceeds available stock.");
        }
        return movement;
    }

    public int getUnitsSold(List<Sale> sales, LocalDate startDate, LocalDate endDate) {
        if (sales == null || !Validation.isValidDate(startDate)
                || !Validation.isValidDate(endDate) || startDate.compareTo(endDate) > 0) {
            throw new IllegalArgumentException("Check the sales list and date range.");
        }
        long total = 0;
        for (Sale sale : sales) {
            if (sale == null) {
                throw new IllegalArgumentException("Invalid sale in list.");
            }
            if (sale.isCompleted() && sale.getDate().compareTo(startDate) >= 0
                    && sale.getDate().compareTo(endDate) <= 0) {
                total += sale.getProductQuantity(productCode);
                if (total > Integer.MAX_VALUE) {
                    throw new IllegalArgumentException("Units sold exceed the allowed limit.");
                }
            }
        }
        return (int) total;
    }

    public boolean isValid() {
        return Validation.isText(productCode) && Validation.isText(name)
                && Validation.isMoney(purchaseCost) && purchaseCost >= 0
                && Validation.isMoney(sellingPrice) && sellingPrice > 0
                && stock >= 0 && minimumStock >= 0;
    }

    public String getProductCode() {
        return productCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (!Validation.isText(name)) {
            throw new IllegalArgumentException("Enter a product name.");
        }
        this.name = name.trim();
    }

    public double getPurchaseCost() {
        return purchaseCost;
    }

    public double getSellingPrice() {
        return sellingPrice;
    }

    public int getStock() {
        return stock;
    }

    public int getMinimumStock() {
        return minimumStock;
    }
}
