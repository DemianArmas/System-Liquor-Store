package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.model.Role;
import ec.edu.espe.systemliquorstore.model.StoreData;
import ec.edu.espe.systemliquorstore.persistence.StoreRepositories;
import ec.edu.espe.systemliquorstore.persistence.UserRepository;
import ec.edu.espe.systemliquorstore.report.InvoicePdf;
import java.nio.file.Path;
import java.util.Optional;

public record ApplicationServices(
        ProductService products,
        InventoryService inventory,
        SupplierService suppliers,
        PurchaseOrderService purchaseOrders,
        SaleService sales,
        CustomerService customers,
        DailyCashService dailyCash,
        ReportService reports,
        UserRepository users,
        String roleId, String username, InvoiceService invoices) {

    public ApplicationServices {
        sales = sales.withRole(Role.fromId(roleId));
    }

    public ApplicationServices(ProductService products, InventoryService inventory, SupplierService suppliers,
            PurchaseOrderService purchaseOrders, SaleService sales, CustomerService customers,
            DailyCashService dailyCash, ReportService reports, UserRepository users) {
        this(products, inventory, suppliers, purchaseOrders, sales, customers, dailyCash, reports,
                users, null, null, defaultInvoices());
    }

    public Optional<String> authenticateRole(String username, char[] password) {
        return LocalAuthenticator.authenticateRole(users, username, password);
    }

    public ApplicationServices withRole(String roleId) {
        return withAccount(roleId, null);
    }

    public ApplicationServices withAccount(String roleId, String username) {
        return new ApplicationServices(products, inventory, suppliers, purchaseOrders, sales, customers,
                dailyCash, reports, users, roleId, username, invoices);
    }

    public boolean isAdministrator() {
        return Role.fromId(roleId) == Role.ADMIN;
    }

    public boolean isSeller() {
        return Role.fromId(roleId) == Role.SELLER;
    }

    public boolean canOpenAdministrationModules() {
        return isAdministrator() || (users == null && roleId == null);
    }

    private static InvoiceService defaultInvoices() {
        return new InvoiceService(new InvoicePdf(), Path.of("reports", "invoices"));
    }

    public static ApplicationServices inMemory() {
        return inMemory(new StoreData());
    }

    public static ApplicationServices inMemory(StoreData data) {
        return create(data, new StoreRepositories(null, null, null, null, null, null));
    }

    public static ApplicationServices mongoBacked(String connectionString) {
        StoreRepositories repositories = StoreRepositories.connect(connectionString);
        return create(repositories.load(), repositories);
    }

    public static ApplicationServices create(StoreData data, StoreRepositories repositories) {
        ProductService products = new ProductService(data, repositories.products());
        SupplierService suppliers = new SupplierService(data, repositories.suppliers());
        CustomerService customers = new CustomerService(data, repositories.customers(), repositories.operations());
        return new ApplicationServices(products,
                new InventoryService(data, products, repositories.operations()), suppliers,
                new PurchaseOrderService(data, products, suppliers, repositories.operations()),
                new SaleService(data, products, customers, repositories.sales(), null), customers,
                new DailyCashService(data, repositories.operations()), new ReportService(data), repositories.users());
    }

    public UserService userManagement() {
        return new UserService(this);
    }
}
