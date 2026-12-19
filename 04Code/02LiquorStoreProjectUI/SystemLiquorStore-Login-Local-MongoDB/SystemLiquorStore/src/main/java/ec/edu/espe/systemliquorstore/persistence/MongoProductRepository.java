package ec.edu.espe.systemliquorstore.persistence;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.StockMovement;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

public final class MongoProductRepository implements ProductRepository {
    private final MongoOperationsRepository operations;
    private final MongoCollection<Document> products;

    public MongoProductRepository(MongoDatabase database, MongoOperationsRepository operations) {
        this.operations = operations;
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

    private void insert(Product product) {
        products.insertOne(toDocument(product));
    }

    @Override
    public void update(Product product) {
        MongoAccess.write(() -> {
            Document fields = toDocument(product);
            fields.remove("productCode");
            fields.remove("stock");
            MongoOperationsRepository.requireMatch(products.updateOne(
                    Filters.eq("productCode", product.getProductCode()), new Document("$set", fields)).getMatchedCount());
        });
    }

    @Override
    public void delete(String code) {
        MongoAccess.write(() -> {
            operations.transaction(session -> {
                MongoOperationsRepository.requireMatch(products.deleteOne(session,
                        Filters.eq("productCode", normalize(code))).getDeletedCount());
                operations.deleteProductMovements(session, normalize(code));
            });
        });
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
            throw new IllegalStateException("Missing MongoDB field " + field);
        }
        return value;
    }

    private static String normalize(String code) {
        return code == null ? "" : code.trim().toUpperCase(java.util.Locale.ROOT);
    }

    @Override
    public void insert(Product product, StockMovement initial) {
        MongoAccess.write(() -> {
            if (initial == null) {
                insert(product);
                return;
            }
            operations.transaction(session -> {
                products.insertOne(session, toDocument(product));
                operations.insertMovement(session, initial);
            });
        });
    }
}
