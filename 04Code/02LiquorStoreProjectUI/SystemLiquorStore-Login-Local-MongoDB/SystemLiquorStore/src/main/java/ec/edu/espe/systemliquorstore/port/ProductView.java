package ec.edu.espe.systemliquorstore.port;

public interface ProductView extends Screen {
    String productCode();
    String productName();
    String purchaseCost();
    String price();
    String stock();
    String minimumStock();
    String date();
    void setDate(String date);
    String selectedProductCode();
    void showProduct(String code, String name, String cost, String price, String stock, String minimum);
    void clearFields();
    void clearProducts();
    void addProductRow(String code, String name, String cost, String price, int stock,
            int minimum, String status);
    void showNextProductCode(String code);
}
