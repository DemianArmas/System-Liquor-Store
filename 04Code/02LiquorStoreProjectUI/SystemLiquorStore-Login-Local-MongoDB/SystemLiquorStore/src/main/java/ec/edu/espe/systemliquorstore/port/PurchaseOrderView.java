package ec.edu.espe.systemliquorstore.port;

import java.util.List;
import java.time.LocalDate;

public interface PurchaseOrderView extends Screen {
    String orderDate();
    String receiveDate();
    String quantity();
    void setOrderDate(String date);
    void setReceiveDate(String date);
    void clearQuantity();
    String selectedProductCode();
    Integer selectedSupplierId();
    int selectedDraftRow();
    Integer selectedOrderId();
    void addSupplier(String label);
    void addProduct(String label);
    void clearOptions();
    void clearDraftRows();
    void addDraftRow(String code, String product, int quantity, String cost, String subtotal);
    void showDraftTotal(String total);
    void clearOrders();
    void addOrderRow(int id, LocalDate orderDate, String supplier, int lines, String total,
            String status, LocalDate receivedDate);
    void editOrder(String supplier, String date, String buttonText);
    void endEdit();
    void showItems(String title, List<Object[]> rows);
}
