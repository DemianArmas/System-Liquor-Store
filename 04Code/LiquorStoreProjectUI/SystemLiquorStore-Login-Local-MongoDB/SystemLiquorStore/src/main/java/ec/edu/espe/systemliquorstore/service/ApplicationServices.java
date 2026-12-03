package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.model.StoreData;
import ec.edu.espe.systemliquorstore.persistence.MongoProductRepository;
import java.util.List;

public record ApplicationServices(
        StoreService store,
        InventoryService inventory,
        SupplierService suppliers,
        PurchaseOrderService purchaseOrders,
        SaleService sales,
        CustomerService customers,
        DailyCashService dailyCash,
        ReportService reports) {

    public static ApplicationServices inMemory() {
        return create(new StoreData(), null);
    }

    public static ApplicationServices mongoBacked(String connectionString) {
        MongoProductRepository repository = new MongoProductRepository(connectionString, "LiquorStoreDB");
        StoreData data = new StoreData();
        List<ec.edu.espe.systemliquorstore.model.Product> products = repository.findAll();
        data.getProducts().addAll(products);
        return create(data, repository);
    }

    private static ApplicationServices create(StoreData data, MongoProductRepository repository) {
        StoreService store = new StoreService(data, repository);
        return new ApplicationServices(
                store,
                new InventoryService(data, store),
                new SupplierService(store),
                new PurchaseOrderService(data, store),
                new SaleService(data, store),
                new CustomerService(data, store),
                new DailyCashService(data),
                new ReportService(data));
    }
}
