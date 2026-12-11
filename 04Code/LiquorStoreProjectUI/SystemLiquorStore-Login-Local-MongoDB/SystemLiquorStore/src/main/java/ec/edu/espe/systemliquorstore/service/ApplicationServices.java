package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.model.StoreData;
import ec.edu.espe.systemliquorstore.persistence.MongoCustomerRepository;
import ec.edu.espe.systemliquorstore.persistence.MongoProductRepository;
import ec.edu.espe.systemliquorstore.persistence.MongoSalesRepository;
import ec.edu.espe.systemliquorstore.persistence.MongoSupplierRepository;
import ec.edu.espe.systemliquorstore.persistence.MongoUserRepository;
import java.util.List;

public record ApplicationServices(
        StoreService store,
        InventoryService inventory,
        SupplierService suppliers,
        PurchaseOrderService purchaseOrders,
        SaleService sales,
        CustomerService customers,
        DailyCashService dailyCash,
        ReportService reports,
        MongoUserRepository authentication,
        String roleId) {

<<<<<<< HEAD
    public ApplicationServices {
        sales = sales.withRole(roleId);
    }

=======
>>>>>>> 050068c9c2521f4bc2d52508b6d9814cf73f633b
    public ApplicationServices(StoreService store, InventoryService inventory, SupplierService suppliers,
            PurchaseOrderService purchaseOrders, SaleService sales, CustomerService customers,
            DailyCashService dailyCash, ReportService reports, MongoUserRepository authentication) {
        this(store, inventory, suppliers, purchaseOrders, sales, customers, dailyCash, reports,
                authentication, null);
    }

    public ApplicationServices withRole(String roleId) {
        return new ApplicationServices(store, inventory, suppliers, purchaseOrders, sales, customers,
                dailyCash, reports, authentication, roleId);
    }

    public boolean isAdministrator() {
        return "admin".equals(roleId);
    }

<<<<<<< HEAD
    public boolean isSeller() {
        return "seller".equals(roleId);
    }

=======
>>>>>>> 050068c9c2521f4bc2d52508b6d9814cf73f633b
    public boolean canOpenAdministrationModules() {
        return authentication == null || isAdministrator();
    }

    public static ApplicationServices inMemory() {
        return create(new StoreData(), null, null, null, null, null);
    }

    public static ApplicationServices mongoBacked(String connectionString) {
        MongoProductRepository repository = new MongoProductRepository(connectionString, "LiquorStoreDB");
        StoreData data = new StoreData();
        MongoSalesRepository salesRepository = new MongoSalesRepository(connectionString, "LiquorStoreDB");
        MongoUserRepository userRepository = new MongoUserRepository(connectionString, "LiquorStoreDB");
        MongoSupplierRepository supplierRepository = new MongoSupplierRepository(connectionString, "LiquorStoreDB");
        MongoCustomerRepository customerRepository = new MongoCustomerRepository(connectionString, "LiquorStoreDB");
        List<ec.edu.espe.systemliquorstore.model.Product> products = repository.findAll();
        data.getProducts().addAll(products);
        data.getSales().addAll(salesRepository.findAll());
        data.getSuppliers().addAll(supplierRepository.findAll());
        data.getCustomers().addAll(customerRepository.findAll());
        return create(data, repository, salesRepository, userRepository, supplierRepository, customerRepository);
    }

    private static ApplicationServices create(StoreData data, MongoProductRepository repository,
            MongoSalesRepository salesRepository, MongoUserRepository userRepository,
            MongoSupplierRepository supplierRepository, MongoCustomerRepository customerRepository) {
        StoreService store = new StoreService(data, repository, supplierRepository, customerRepository);
        return new ApplicationServices(
                store,
                new InventoryService(data, store),
                new SupplierService(store),
                new PurchaseOrderService(data, store),
                new SaleService(data, store, salesRepository),
                new CustomerService(data, store),
                new DailyCashService(data),
                new ReportService(data),
                userRepository);
    }
}
