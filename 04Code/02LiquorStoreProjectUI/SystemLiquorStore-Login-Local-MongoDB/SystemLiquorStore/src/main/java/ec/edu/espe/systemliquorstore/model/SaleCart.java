package ec.edu.espe.systemliquorstore.model;

import ec.edu.espe.systemliquorstore.util.Validation;
import java.util.ArrayList;
import java.util.List;

public final class SaleCart {

    public record Line(String productCode, int quantity) {
    }

    public record Summary(double subtotal, double discount, double total, double profit, double margin) {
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
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        long inCart = lines.stream()
                .filter(line -> line.productCode().equalsIgnoreCase(product.getProductCode()))
                .mapToLong(Line::quantity)
                .sum();
        if (inCart + quantity > product.getStock()) {
            throw new IllegalArgumentException("Stock insuficiente para " + product.getName()
                    + ". Disponible: " + product.getStock() + ".");
        }
        lines.add(new Line(product.getProductCode(), quantity));
    }

    public void remove(int row) {
        if (row < 0 || row >= lines.size()) {
            throw new IllegalArgumentException("Seleccione una línea del carrito para quitar.");
        }
        lines.remove(row);
    }

    public void applyDiscount(double percentage) {
        if (!Validation.isFinite(percentage) || percentage < 0 || percentage >= 100) {
            throw new IllegalArgumentException("El descuento debe estar entre 0% y menos de 100%.");
        }
        discountPercentage = percentage;
    }

    public void clear() {
        lines.clear();
        discountPercentage = 0.0;
    }

    public Summary summarize(List<SaleItem> items) {
        double subtotal = 0.0;
        double purchaseCost = 0.0;
        for (SaleItem item : items) {
            subtotal += item.calculateSubtotal();
            purchaseCost += item.calculatePurchaseCost();
        }
        double roundedSubtotal = Validation.roundMoney(subtotal);
        double discount = Validation.roundMoney(roundedSubtotal * discountPercentage / 100.0);
        double total = Validation.roundMoney(roundedSubtotal - discount);
        double profit = Validation.roundMoney(total - purchaseCost);
        double margin = total > 0 ? Validation.roundMoney(profit / total * 100.0) : 0.0;
        return new Summary(roundedSubtotal, discount, total, profit, margin);
    }
}
