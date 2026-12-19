package ec.edu.espe.systemliquorstore.model;

import ec.edu.espe.systemliquorstore.util.Validation;
import java.util.ArrayList;
import java.util.List;

public final class SaleCart {

    public record Line(String productCode, int quantity) {
    }

    private final List<Line> lines = new ArrayList<>();
    private double discountPercentage;

    public List<Line> getLines() {
        return List.copyOf(lines);
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    public double getDiscountPercentage() {
        return discountPercentage;
    }

    public void add(Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        long inCart = lines.stream()
                .filter(line -> line.productCode().equalsIgnoreCase(product.getProductCode()))
                .mapToLong(Line::quantity)
                .sum();
        if (inCart + quantity > product.getStock()) {
            throw new IllegalArgumentException("Insufficient stock for " + product.getName()
                    + ". Available: " + product.getStock() + ".");
        }
        lines.add(new Line(product.getProductCode(), quantity));
    }

    public void remove(int row) {
        if (row < 0 || row >= lines.size()) {
            throw new IllegalArgumentException("Select a cart line to remove.");
        }
        lines.remove(row);
    }

    public void applyDiscount(double percentage) {
        if (!Validation.isFinite(percentage) || percentage < 0 || percentage >= 100) {
            throw new IllegalArgumentException("Discount must be at least 0% and below 100%.");
        }
        discountPercentage = percentage;
    }

    public void clear() {
        lines.clear();
        discountPercentage = 0.0;
    }

    public SaleTotals summarize(List<SaleItem> items) {
        return SaleTotals.calculate(items, discountPercentage);
    }
}
