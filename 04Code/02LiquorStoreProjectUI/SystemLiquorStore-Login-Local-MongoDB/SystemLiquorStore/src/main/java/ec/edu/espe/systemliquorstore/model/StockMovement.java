package ec.edu.espe.systemliquorstore.model;

import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;
import java.util.Locale;

public class StockMovement {
    private MovementSource source;
    private int sourceId;
    private int movementId;
    private LocalDate date;
    private String productCode;
    private MovementType movementType;
    private int quantity;

    public StockMovement(int movementId, LocalDate date, String productCode,
            String movementType, int quantity) {
        this(movementId, date, productCode, movementType, quantity, MovementSource.MANUAL.name(), 0);
    }

    public StockMovement(int movementId, LocalDate date, String productCode,
            String movementType, int quantity, String source, int sourceId) {
        this.source = MovementSource.parse(source);
        this.sourceId = sourceId;
        this.movementId = movementId;
        this.date = date;
        this.productCode = productCode == null ? "" : productCode.trim().toUpperCase(Locale.ROOT);
        this.movementType = MovementType.parse(movementType);
        this.quantity = quantity;
        if (!isValid()) {
            throw new IllegalArgumentException("Check movement date, product, type and quantity.");
        }
    }

    public boolean isValid() {
        return movementId > 0 && Validation.isValidDate(date) && !date.isAfter(LocalDate.now())
                && Validation.isText(productCode)
                && movementType != null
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
        return movementType().name();
    }

    public MovementType movementType() {
        return movementType;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getSource() {
        return source().name();
    }

    public MovementSource source() {
        return source == null ? MovementSource.MANUAL : source;
    }

    public int getSourceId() {
        return sourceId;
    }

    public boolean isManual() {
        return source() == MovementSource.MANUAL;
    }
}
