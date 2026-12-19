package ec.edu.espe.systemliquorstore.model;

import ec.edu.espe.systemliquorstore.util.Validation;
import java.util.List;

public record SaleTotals(double subtotal, double discount, double total, double profit) {
    public static SaleTotals calculate(List<SaleItem> items, double percentage) {
        if (!Validation.isFinite(percentage) || percentage < 0 || percentage >= 100) {
            throw new IllegalArgumentException("Enter a discount from 0 up to but excluding 100.");
        }
        double revenue = 0;
        double cost = 0;
        for (SaleItem item : items) {
            revenue += item.calculateSubtotal();
            cost += item.calculatePurchaseCost();
        }
        double subtotal = Validation.roundMoney(revenue);
        double discount = Validation.roundMoney(subtotal * (percentage / 100.0));
        double total = Validation.roundMoney(subtotal - discount);
        return new SaleTotals(subtotal, discount, total, Validation.roundMoney(total - cost));
    }

    public double margin() {
        return total > 0 ? Validation.roundMoney(profit / total * 100.0) : 0;
    }
}
