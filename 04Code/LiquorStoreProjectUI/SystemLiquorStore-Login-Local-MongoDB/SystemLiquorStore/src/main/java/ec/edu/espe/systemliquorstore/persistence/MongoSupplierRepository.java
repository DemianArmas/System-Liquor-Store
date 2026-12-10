package ec.edu.espe.systemliquorstore.persistence;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Supplier;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.or;
import static com.mongodb.client.model.Updates.combine;
import static com.mongodb.client.model.Updates.set;

public final class MongoSupplierRepository implements AutoCloseable {
    private final MongoClient client;
    private final MongoCollection<Document> suppliers;
    private final MongoCollection<Document> purchaseOrders;

    public MongoSupplierRepository(String connectionString, String databaseName) {
        if (connectionString == null || connectionString.isBlank()) {
            throw new IllegalArgumentException("Configure la variable de entorno MONGODB_URI.");
        }
        client = MongoClients.create(connectionString);
        var database = client.getDatabase(databaseName);
        suppliers = database.getCollection("suppliers");
        purchaseOrders = database.getCollection("purchaseOrders");
        suppliers.createIndex(Indexes.ascending("supplierId"),
                new IndexOptions().unique(true).name("uq_supplier_id"));
    }

    public List<Supplier> findAll() {
        List<Supplier> result = new ArrayList<>();
        for (Document document : suppliers.find().sort(Indexes.ascending("supplierId"))) {
            result.add(new Supplier(document.get("supplierId", Number.class).intValue(),
                    document.getString("name"), document.getString("contact")));
        }
        return result;
    }

    public void insert(Supplier supplier) {
        suppliers.insertOne(new Document("supplierId", supplier.getSupplierId())
                .append("name", supplier.getName())
                .append("contact", supplier.getContact()));
    }

    public void update(Supplier supplier) {
        var result = suppliers.updateOne(eq("supplierId", supplier.getSupplierId()),
                combine(set("name", supplier.getName()), set("contact", supplier.getContact())));
        if (result.getMatchedCount() != 1) {
            throw new IllegalStateException("El proveedor ya no existe en MongoDB.");
        }
    }

    public void delete(int id) {
        if (purchaseOrders.find(or(eq("supplierId", id), eq("idProveedor", id))).first() != null) {
            throw new BusinessRuleException("El proveedor tiene pedidos registrados y no se puede eliminar.");
        }
        if (suppliers.deleteOne(eq("supplierId", id)).getDeletedCount() != 1) {
            throw new IllegalStateException("El proveedor ya no existe en MongoDB.");
        }
    }

    @Override
    public void close() {
        client.close();
    }
}
