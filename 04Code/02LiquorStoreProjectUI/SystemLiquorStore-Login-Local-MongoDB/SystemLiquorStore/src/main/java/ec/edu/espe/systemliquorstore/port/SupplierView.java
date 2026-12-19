package ec.edu.espe.systemliquorstore.port;

public interface SupplierView extends Screen {
    String supplierName();
    String contact();
    int selectedSupplierId();
    void showSupplier(String name, String contact);
    void clearFields();
    void clearSuppliers();
    void addSupplierRow(int id, String name, String contact);
}
