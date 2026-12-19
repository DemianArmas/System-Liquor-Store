package ec.edu.espe.systemliquorstore.model;

import ec.edu.espe.systemliquorstore.util.Validation;
import java.util.Locale;

public class PurchaseOrderItem {
    private String productCode;
    private int quantity;

    public PurchaseOrderItem(String productCode, int quantity) {
        this.productCode = productCode == null ? "" : productCode.trim().toUpperCase(Locale.ROOT);
        this.quantity = quantity;
        if (!Validation.isText(this.productCode) || this.quantity <= 0) {
            throw new IllegalArgumentException("Select a product and enter a positive quantity.");
        }
    }

    public boolean isValid() {
        return Validation.isText(productCode) && quantity > 0;
    }

    public String getProductCode() {
        return productCode;
    }

    public int getQuantity() {
        return quantity;
    }
}
