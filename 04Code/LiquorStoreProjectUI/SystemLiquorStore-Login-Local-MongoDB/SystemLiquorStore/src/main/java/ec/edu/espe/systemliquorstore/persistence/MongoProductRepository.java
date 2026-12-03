package ec.edu.espe.systemliquorstore.persistence;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.ReplaceOptions;
import ec.edu.espe.systemliquorstore.model.Product;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

/** MongoDB persistence adapter for the products collection. */
public final class MongoProductRepository implements AutoCloseable {
    private final MongoClient client;
    private final MongoCollection<Document> products;

    public MongoProductRepository(String connectionString, String databaseName) {
        if (connectionString == null || connectionString.isBlank()) {
            throw new IllegalArgumentException("Configure la variable de entorno MONGODB_URI.");
        }
        client = MongoClients.create(connectionString);
        MongoDatabase database = client.getDatabase(databaseName);
        products = database.getCollection("products");
        products.createIndex(Indexes.ascending("productCode"),
                new IndexOptions().unique(true).name("uq_product_code"));
    }

    public List<Product> findAll() {
        List<Product> result = new ArrayList<>();
        for (Document document : products.find()) {
            result.add(toProduct(document));
        }
        return result;
    }

    public Product findByCode(String code) {
        Document document = products.find(Filters.eq("productCode", normalize(code))).first();
        return document == null ? null : toProduct(document);
    }

    public void insert(Product product) {
        products.insertOne(toDocument(product));
    }

    public void update(Product product) {
        products.replaceOne(Filters.eq("productCode", product.getProductCode()),
                toDocument(product), new ReplaceOptions().upsert(false));
    }

    public void delete(String code) {
        products.deleteOne(Filters.eq("productCode", normalize(code)));
    }

    private Document toDocument(Product product) {
        return new Document("productCode", product.getProductCode())
                .append("name", product.getName())
                .append("purchaseCost", product.getPurchaseCost())
                .append("sellingPrice", product.getSellingPrice())
                .append("stock", product.getStock())
                .append("minimumStock", product.getMinimumStock());
    }

    private Product toProduct(Document document) {
        return new Product(
                document.getString("productCode"),
                document.getString("name"),
                number(document, "purchaseCost").doubleValue(),
                number(document, "sellingPrice").doubleValue(),
                number(document, "stock").intValue(),
                number(document, "minimumStock").intValue());
    }

    private Number number(Document document, String field) {
        Number value = document.get(field, Number.class);
        if (value == null) {
            throw new IllegalStateException("El documento de MongoDB no contiene el campo " + field);
        }
        return value;
    }

    private static String normalize(String code) {
        return code == null ? "" : code.trim().toUpperCase(java.util.Locale.ROOT);
    }

    @Override
    public void close() {
        client.close();
    }
}
