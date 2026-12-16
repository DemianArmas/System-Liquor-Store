package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.model.CashExpense;
import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.model.CustomerPayment;
import ec.edu.espe.systemliquorstore.model.DailyCashRecord;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.PurchaseOrder;
import ec.edu.espe.systemliquorstore.model.PurchaseOrderItem;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.StockMovement;
import ec.edu.espe.systemliquorstore.model.Supplier;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.service.InvoiceService;
import ec.edu.espe.systemliquorstore.service.ReportService;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public final class StoreController {

    private final ApplicationServices services;
    private final InvoiceService invoiceService = new InvoiceService();

    public StoreController(ApplicationServices services) {
        this.services = services;
    }

    public List<Product> getProducts() {
        return services.store().getProducts();
    }

    public Product findProduct(String code) {
        return services.store().findProduct(code);
    }

    public void registerProduct(Product product, LocalDate date) {
        services.inventory().registerProduct(product, date);
    }

    public void updateProduct(String code, String name, double cost, double price, int minStock) {
        services.store().updateProduct(code, name, cost, price, minStock);
    }

    public void deleteProduct(String code) {
        services.store().deleteProduct(code);
    }

    public Supplier registerSupplier(String name, String contact) {
        return services.suppliers().registerSupplier(name, contact);
    }

    public List<Supplier> getSuppliers() {
        return services.store().getSuppliers();
    }

    public Supplier findSupplier(int id) {
        return services.store().findSupplier(id);
    }

    public void updateSupplier(int id, String name, String contact) {
        services.store().updateSupplier(id, name, contact);
    }

    public void deleteSupplier(int id) {
        services.store().deleteSupplier(id);
    }

    public Customer registerCustomer(String name) {
        return services.customers().registerCustomer(name);
    }

    public Customer registerCustomer(String name, String cedula) {
        return services.customers().registerCustomer(name, cedula);
    }

    public void updateCustomer(int id, String name) {
        services.customers().updateCustomer(id, name);
    }

    public void updateCustomer(int id, String name, String cedula) {
        services.customers().updateCustomer(id, name, cedula);
    }

    public void deleteCustomer(int id) {
        services.customers().deleteCustomer(id);
    }

    public List<Customer> getCustomers() {
        return services.customers().getCustomers();
    }

    public Customer findCustomer(int id) {
        return services.customers().findCustomer(id);
    }

    public double getOutstandingBalance(int id) {
        return services.customers().getOutstandingBalance(id);
    }

    public CustomerPayment registerPayment(int id, LocalDate date, double amount) {
        return services.customers().registerPayment(id, date, amount);
    }

    public List<CustomerPayment> getPayments() {
        return services.customers().getPayments();
    }

    public Product registerEntry(String code, int quantity, LocalDate date) {
        return services.inventory().registerEntry(code, quantity, date);
    }

    public Product registerExit(String code, int quantity, LocalDate date) {
        return services.inventory().registerExit(code, quantity, date);
    }

    public List<StockMovement> getMovements() {
        return services.inventory().getMovements();
    }

    public List<Product> getLowStockProducts() {
        return services.inventory().getLowStockProducts();
    }

    public PurchaseOrder registerOrder(int supplierId, LocalDate date, List<PurchaseOrderItem> items) {
        return services.purchaseOrders().registerOrder(supplierId, date, items);
    }

    public void receiveOrder(int id, LocalDate date) {
        services.purchaseOrders().receiveOrder(id, date);
    }

    public List<PurchaseOrder> getOrders() {
        return services.purchaseOrders().getOrders();
    }

    public Sale createDraftSale(LocalDate date, String seller, String paymentType, Integer customerId) {
        return services.sales().createDraftSale(date, seller, paymentType, customerId);
    }

    public void addProductToSale(Sale sale, String code, int quantity) {
        services.sales().addProductToSale(sale, code, quantity);
    }

    public void completeSale(Sale sale) {
        services.sales().completeSale(sale);
    }

    public List<Sale> getCompletedSales() {
        return services.sales().getCompletedSales();
    }

    public List<Sale> getCompletedSalesByDate(LocalDate date) {
        return services.sales().getCompletedSalesByDate(date);
    }

    public void deleteSale(int saleId) {
        services.sales().deleteSale(saleId);
    }

    public Path generateInvoice(Sale sale, String customerName) throws IOException {
        return invoiceService.generate(sale, customerName, Path.of("reports", "invoices"));
    }

    public DailyCashRecord openCash(LocalDate date, double amount) {
        return services.dailyCash().openCash(date, amount);
    }

    public DailyCashRecord findCashByDate(LocalDate date) {
        return services.dailyCash().findByDate(date);
    }

    public CashExpense addExpense(LocalDate date, String description, double amount) {
        return services.dailyCash().addExpense(date, description, amount);
    }

    public void recordCashCount(LocalDate date, double amount) {
        services.dailyCash().recordCount(date, amount);
    }

    public double expectedCash(LocalDate date) {
        return services.dailyCash().calculateExpectedCash(date);
    }

    public double cashDifference(LocalDate date) {
        return services.dailyCash().calculateDifference(date);
    }

    public double cashSales(LocalDate date) {
        return services.dailyCash().getCashSalesTotalForDate(date);
    }

    public double customerPayments(LocalDate date) {
        return services.dailyCash().getCustomerPaymentsTotalForDate(date);
    }

    public ReportService.PeriodSummary summarizePeriod(LocalDate start, LocalDate end) {
        return services.reports().summarizePeriod(start, end);
    }

    public List<ReportService.BestSellerRow> getBestSellers(LocalDate start, LocalDate end) {
        return services.reports().getBestSellers(start, end);
    }

    public Path exportPdf(ReportService.PdfType type, String dir, LocalDate start, LocalDate end) throws IOException {
        return services.reports().exportPdf(type, dir, start, end);
    }

    public Path exportInventoryCsv(String dir) throws IOException {
        return services.reports().exportInventoryCsv(dir);
    }

    public Path exportSalesCsv(String dir, LocalDate start, LocalDate end) throws IOException {
        return services.reports().exportSalesCsv(dir, start, end);
    }

    public Path exportCustomerBalancesCsv(String dir) throws IOException {
        return services.reports().exportCustomerBalancesCsv(dir);
    }
}
