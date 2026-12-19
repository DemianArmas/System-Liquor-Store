package ec.edu.espe.systemliquorstore.port;

public interface CustomerView extends Screen {
    String customerName();
    String nationalId();
    void focusNationalId();
    void showCustomer(String name, String nationalId);
    void clearFields();
}
