package ec.edu.espe.systemliquorstore.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class StoreData {
    private final List<Product> products;
    private final List<StockMovement> movements;
    private final List<Supplier> suppliers;
    private final List<PurchaseOrder> orders;
    private final List<Sale> sales;
    private final List<Customer> customers;
    private final List<CustomerPayment> payments;
    private final List<DailyCashRecord> cashRecords;

    public StoreData() {
        products = new ArrayList<>();
        movements = new ArrayList<>();
        suppliers = new ArrayList<>();
        orders = new ArrayList<>();
        sales = new ArrayList<>();
        customers = new ArrayList<>();
        payments = new ArrayList<>();
        cashRecords = new ArrayList<>();
    }

    public StoreData(List<Product> products, List<StockMovement> movements,
            List<Supplier> suppliers, List<PurchaseOrder> orders,
            List<Sale> sales, List<Customer> customers,
            List<CustomerPayment> payments, List<DailyCashRecord> cashRecords) {
        this.products = new ArrayList<>(products);
        this.movements = new ArrayList<>(movements);
        this.suppliers = new ArrayList<>(suppliers);
        this.orders = new ArrayList<>(orders);
        this.sales = new ArrayList<>(sales);
        this.customers = new ArrayList<>(customers);
        this.payments = new ArrayList<>(payments);
        this.cashRecords = new ArrayList<>(cashRecords);
    }

    public boolean isValid() {
        return getValidationError().isEmpty();
    }

    public String getValidationError() {
        return new StoreDataValidator().validate(this);
    }

    public List<Product> getProducts() {
        return Collections.unmodifiableList(products);
    }

    public void addProduct(Product product) {
        products.add(Objects.requireNonNull(product));
    }

    public void removeProduct(Product product) {
        products.remove(product);
        movements.removeIf(movement -> movement.getProductCode().equals(product.getProductCode()));
    }

    public List<StockMovement> getMovements() {
        return Collections.unmodifiableList(movements);
    }

    public void addMovement(StockMovement movement) {
        movements.add(Objects.requireNonNull(movement));
    }

    public void removeMovement(StockMovement movement) {
        movements.remove(movement);
    }

    public void replaceMovement(StockMovement previous, StockMovement replacement) {
        movements.set(movements.indexOf(previous), Objects.requireNonNull(replacement));
    }

    public List<Supplier> getSuppliers() {
        return Collections.unmodifiableList(suppliers);
    }

    public void addSupplier(Supplier supplier) {
        suppliers.add(Objects.requireNonNull(supplier));
    }

    public void removeSupplier(Supplier supplier) {
        suppliers.remove(supplier);
    }

    public List<PurchaseOrder> getOrders() {
        return Collections.unmodifiableList(orders);
    }

    public void addOrder(PurchaseOrder order) {
        orders.add(Objects.requireNonNull(order));
    }

    public void removeOrder(PurchaseOrder order) {
        orders.remove(order);
    }

    public void replaceOrder(PurchaseOrder previous, PurchaseOrder replacement) {
        orders.set(orders.indexOf(previous), Objects.requireNonNull(replacement));
    }

    public List<Sale> getSales() {
        return Collections.unmodifiableList(sales);
    }

    public void addSale(Sale sale) {
        sales.add(Objects.requireNonNull(sale));
    }

    public void removeSale(Sale sale) {
        sales.remove(sale);
    }

    public List<Customer> getCustomers() {
        return Collections.unmodifiableList(customers);
    }

    public void addCustomer(Customer customer) {
        customers.add(Objects.requireNonNull(customer));
    }

    public void removeCustomer(Customer customer) {
        customers.remove(customer);
    }

    public List<CustomerPayment> getPayments() {
        return Collections.unmodifiableList(payments);
    }

    public void addPayment(CustomerPayment payment) {
        payments.add(Objects.requireNonNull(payment));
    }

    public void removePayment(CustomerPayment payment) {
        payments.remove(payment);
    }

    public void replacePayment(CustomerPayment previous, CustomerPayment replacement) {
        payments.set(payments.indexOf(previous), Objects.requireNonNull(replacement));
    }

    public List<DailyCashRecord> getCashRecords() {
        return Collections.unmodifiableList(cashRecords);
    }

    public void addCashRecord(DailyCashRecord cashRecord) {
        cashRecords.add(Objects.requireNonNull(cashRecord));
    }
}
