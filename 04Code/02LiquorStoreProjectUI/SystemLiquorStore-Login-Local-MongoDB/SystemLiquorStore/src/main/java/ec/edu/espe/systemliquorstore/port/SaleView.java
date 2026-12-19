package ec.edu.espe.systemliquorstore.port;

public interface SaleView extends Screen {
    String date();
    String birthDate();
    String quantity();
    String discount();
    void setDate(String date);
    void resetDiscount();
    void clearBirthDate();
    void clearQuantity();
    String selectedProductCode();
    int selectedCartRow();
    String seller();
    String paymentType();
    Integer customerId();
    void showAgeStatus(String status, boolean verified);
    void clearCart();
    void addCartRow(Object[] values);
    void showTotals(String subtotal, String discount, String total, String profit);
    void setSellers(String[] sellers, boolean enabled);
    void setPaymentTypes(String[] types);
    void clearOptions();
    void addCustomer(String label);
    void addProduct(String label);
}
