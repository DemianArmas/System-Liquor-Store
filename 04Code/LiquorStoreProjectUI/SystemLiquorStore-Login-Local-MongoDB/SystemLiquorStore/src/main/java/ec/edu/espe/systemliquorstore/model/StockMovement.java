package ec.edu.espe.systemliquorstore.model;

import com.google.gson.annotations.SerializedName;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;
import java.util.Locale;

public class StockMovement {
    @SerializedName("idMovimiento")
    private int movementId;
    @SerializedName("fecha")
    private LocalDate date;
    @SerializedName("codigoProducto")
    private String productCode;
    @SerializedName("tipoMovimiento")
    private String movementType;
    @SerializedName("cantidad")
    private int quantity;

    public StockMovement(int movementId, LocalDate date, String productCode,
            String movementType, int quantity) {
        this.movementId = movementId;
        this.date = date;
        this.productCode = productCode == null ? "" : productCode.trim().toUpperCase(Locale.ROOT);
        this.movementType = movementType == null ? "" : movementType.trim().toUpperCase(Locale.ROOT);
        this.quantity = quantity;
        if (!isValid()) {
            throw new IllegalArgumentException("Revise los datos del movimiento de inventario.");
        }
    }

    public boolean isValid() {
        return movementId > 0 && Validation.isValidDate(date) && !date.isAfter(LocalDate.now())
                && Validation.isText(productCode)
                && ("ENTRY".equals(movementType) || "EXIT".equals(movementType))
                && quantity > 0;
    }

    public int getMovementId() {
        return movementId;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getProductCode() {
        return productCode;
    }

    public String getMovementType() {
        return movementType;
    }

    public int getQuantity() {
        return quantity;
    }
}
