package ec.edu.espe.systemliquorstore.port;

import java.time.LocalDate;

public interface InventoryView extends Screen {
    void focusLowStock();
    void focusMovements();
    String date();
    String quantity();
    void setDate(String date);
    void clearQuantity();
    String selectedCode();
    void clearInventory();
    void addProduct(String label);
    void selectProduct(String label);
    void addLowStockRow(String code, String name, int stock, int minimum);
    void showStockStatus(String message, boolean sufficient);
    void addMovement(int id, LocalDate date, String code, String product, String type,
            int quantity, String source);
    Integer selectedMovementId();
}
