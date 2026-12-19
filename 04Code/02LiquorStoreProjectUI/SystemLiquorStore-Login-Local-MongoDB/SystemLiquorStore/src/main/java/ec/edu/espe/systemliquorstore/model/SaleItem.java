package ec.edu.espe.systemliquorstore.model;

import ec.edu.espe.systemliquorstore.util.Validation;
import java.util.Locale;

public class SaleItem {
    private String productCode;
    private String productName;
    private int quantity;
    private double unitPurchaseCost;
    private double unitSellingPrice;

    private SaleItem() { }

    public SaleItem(String productCode, String productName, int quantity,
            double unitPurchaseCost, double unitSellingPrice) {
        if (!Validation.isText(productCode) || !Validation.isText(productName)
                || quantity <= 0 || !Validation.isMoney(unitPurchaseCost)
                || unitPurchaseCost < 0 || !Validation.isMoney(unitSellingPrice)
                || unitSellingPrice <= 0
                || !Validation.isFinite(quantity * unitPurchaseCost)
                || !Validation.isFinite(quantity * unitSellingPrice)) {
            throw new IllegalArgumentException("Invalid sale line.");
        }
        this.productCode = productCode.trim().toUpperCase(Locale.ROOT);
        this.productName = productName.trim();
        this.quantity = quantity;
        this.unitPurchaseCost = unitPurchaseCost;
        this.unitSellingPrice = unitSellingPrice;
    }

    public double calculateSubtotal() {
        return Validation.roundMoney(quantity * unitSellingPrice);
    }

    public double calculatePurchaseCost() {
        return Validation.roundMoney(quantity * unitPurchaseCost);
    }

    public boolean isValid() {
        return Validation.isText(productCode) && Validation.isText(productName)
                && quantity > 0 && Validation.isMoney(unitPurchaseCost)
                && unitPurchaseCost >= 0 && Validation.isMoney(unitSellingPrice)
                && unitSellingPrice > 0
                && Validation.isFinite(quantity * unitPurchaseCost)
                && Validation.isFinite(quantity * unitSellingPrice);
    }

    public String getProductCode() {
        return productCode;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPurchaseCost() {
        return unitPurchaseCost;
    }

    public double getUnitSellingPrice() {
        return unitSellingPrice;
    }
}
