package ec.edu.espe.systemliquorstore.persistence;

import com.mongodb.client.MongoClients;
import ec.edu.espe.systemliquorstore.model.StoreData;

public record StoreRepositories(ProductRepository products, SupplierRepository suppliers,
        CustomerRepository customers, SalesRepository sales, OperationsRepository operations,
        UserRepository users) {

    public static StoreRepositories connect(String uri) {
        if (uri == null || uri.isBlank()) {
            throw new IllegalArgumentException("Set the MONGODB_URI environment variable.");
        }
        var client = MongoClients.create(uri);
        try {
            var database = client.getDatabase("LiquorStoreDB");
            new DatabaseSeeder(database).initialize();
            var operations = new MongoOperationsRepository(client, database);
            var repositories = new StoreRepositories(new MongoProductRepository(database, operations),
                    new MongoSupplierRepository(database), new MongoCustomerRepository(database),
                    new MongoSalesRepository(client, database), operations, new MongoUserRepository(database));
            Runtime.getRuntime().addShutdownHook(new Thread(client::close));
            return repositories;
        } catch (RuntimeException exception) {
            client.close();
            throw exception;
        }
    }

    public StoreData load() {
        StoreData data = new StoreData();
        products.findAll().forEach(data::addProduct);
        suppliers.findAll().forEach(data::addSupplier);
        customers.findAll().forEach(data::addCustomer);
        sales.findAll().forEach(data::addSale);
        operations.load(data);
        return data;
    }
}
