package ec.edu.espe.systemliquorstore.persistence;

import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import ec.edu.espe.systemliquorstore.model.MovementType;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.SaleItem;
import ec.edu.espe.systemliquorstore.model.StockMovement;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.bson.Document;

public final class MongoSalesRepository implements SalesRepository {
    private final MongoClient client;
    private final MongoCollection<Document> sales;
    private final MongoCollection<Document> saleItems;
    private final MongoCollection<Document> products;
    private final MongoCollection<Document> movements;

    public MongoSalesRepository(MongoClient client, MongoDatabase database) {
        this.client = client;
        sales = database.getCollection("sales");
        saleItems = database.getCollection("saleItems");
        products = database.getCollection("products");
        movements = database.getCollection("stockMovements");
        sales.createIndex(Indexes.ascending("saleId"),
                new IndexOptions().unique(true).sparse(true).name("uq_sales_sale_id"));
        saleItems.createIndex(Indexes.ascending("saleId"),
                new IndexOptions().name("ix_sale_items_sale_id"));
    }

    public List<Sale> findAll() {
        List<Sale> result = new ArrayList<>();
        for (Document header : sales.find().sort(Indexes.ascending("saleId", "idVenta"))) {
            boolean completed = bool(header, "completed", "completada");
            if (!completed) continue;
            int id = integer(header, "saleId", "idVenta");
            List<SaleItem> lines = embeddedItems(header);
            if (lines.isEmpty()) {
                for (Document line : saleItems.find(Filters.or(
                        Filters.eq("saleId", id), Filters.eq("idVenta", id)))) {
                    lines.add(toSaleItem(line));
                }
            }
            try {
                result.add(Sale.restoreCompleted(id,
                        saleDate(header),
                        string(header, "seller", "vendedor"),
                        string(header, "paymentType", "tipoPago"),
                        integer(header, "customerId", "idCliente"), lines,
                        decimal(header, "subtotal", "subtotal"),
                        decimal(header, "discountPercentage", "porcentajeDescuento"),
                        decimal(header, "discountAmount", "valorDescuento"),
                        decimal(header, "totalAmount", "total"),
                        bool(header, "ageVerified", "edadVerificada")));
            } catch (RuntimeException e) {
                throw new IllegalStateException("Sale " + id
                        + " does not match the saved details. Check the document"
                        + " or the saleItems collection.", e);
            }
        }
        return result;
    }

    @Override
    public int highestSaleId() {
        return MongoAccess.read(() -> {
            int highest = 0;
            for (Document document : sales.find().projection(new Document("saleId", 1).append("idVenta", 1))) {
                highest = Math.max(highest, integer(document, "saleId", "idVenta"));
            }
            return highest;
        });
    }

    @Override
    public void insertCompleted(Sale sale, List<Product> inventory, List<StockMovement> exits) {
        MongoAccess.write(() -> {
            if (sale == null || !sale.isValid() || inventory == null) {
                throw new IllegalArgumentException("Only valid completed sales can be saved.");
            }
            int id = sale.getSaleId();
            Document header = new Document("saleId", id)
                    .append("idVenta", id)
                    .append("date", sale.getDate().toString())
                    .append("seller", sale.getSeller())
                    .append("paymentType", sale.getPaymentType())
                    .append("customerId", sale.getCustomerId())
                    .append("subtotal", sale.getSubtotal())
                    .append("discountPercentage", sale.getDiscountPercentage())
                    .append("discountAmount", sale.getDiscountAmount())
                    .append("totalAmount", sale.getTotalAmount())
                    .append("ageVerified", sale.isAgeVerified())
                    .append("completed", true);
            List<Document> lines = new ArrayList<>();
            for (SaleItem item : sale.getItems()) {
                lines.add(new Document("saleId", id)
                        .append("productCode", item.getProductCode())
                        .append("productName", item.getProductName())
                        .append("quantity", item.getQuantity())
                        .append("unitPurchaseCost", item.getUnitPurchaseCost())
                        .append("unitSellingPrice", item.getUnitSellingPrice()));
            }
            try (ClientSession session = client.startSession()) {
                session.withTransaction(() -> {
                    saveMovements(session, inventory, exits);
                    sales.insertOne(session, header);
                    saleItems.insertMany(session, lines);
                    return null;
                });
            }
        });
    }

    @Override
    public void deleteCompleted(Sale sale, List<Product> inventory, List<StockMovement> reversals) {
        MongoAccess.write(() -> {
            if (sale == null || !sale.isCompleted() || inventory == null) {
                throw new IllegalArgumentException("Select a completed sale to delete.");
            }
            int id = sale.getSaleId();
            try (ClientSession session = client.startSession()) {
                session.withTransaction(() -> {
                    saveMovements(session, inventory, reversals);
                    var filter = Filters.or(Filters.eq("saleId", id), Filters.eq("idVenta", id));
                    DeleteResult deleted = sales.deleteOne(session, filter);
                    MongoOperationsRepository.requireMatch(deleted.getDeletedCount());
                    saleItems.deleteMany(session, filter);
                    return null;
                });
            }
        });
    }

    private static LocalDate saleDate(Document header) {
        Object date = value(header, "date", "fecha");
        if (date instanceof Date timestamp) {
            return timestamp.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
        }
        return LocalDate.parse(string(header, "date", "fecha"));
    }

    private static Object value(Document d, String first, String second) {
        return d.containsKey(first) ? d.get(first) : d.get(second);
    }

    private static List<SaleItem> embeddedItems(Document header) {
        Object rawItems = value(header, "details", "detalles");
        if (rawItems == null) rawItems = header.get("items");
        List<SaleItem> result = new ArrayList<>();
        if (rawItems instanceof List<?> documents) {
            for (Object rawLine : documents) {
                if (rawLine instanceof Document line) result.add(toSaleItem(line));
            }
        }
        return result;
    }

    private static SaleItem toSaleItem(Document line) {
        return new SaleItem(
                string(line, "productCode", "codigoProducto"),
                string(line, "productName", "nombreProducto"),
                integer(line, "quantity", "cantidad"),
                decimal(line, "unitPurchaseCost", "costoUnitario"),
                decimal(line, "unitSellingPrice", "precioUnitario"));
    }

    private static String string(Document d, String first, String second) {
        Object v = value(d, first, second);
        return v == null ? "" : v.toString();
    }

    private static int integer(Document d, String first, String second) {
        Object v = value(d, first, second);
        if (v instanceof Number n) return n.intValue();
        if (v instanceof String s) return Integer.parseInt(s.trim());
        return 0;
    }

    private static double decimal(Document d, String first, String second) {
        Object v = value(d, first, second);
        if (v instanceof Number n) return n.doubleValue();
        if (v instanceof String s) return Double.parseDouble(s.trim());
        return 0.0;
    }

    private static boolean bool(Document d, String first, String second) {
        Object v = value(d, first, second);
        return v instanceof Boolean b ? b : v != null && Boolean.parseBoolean(v.toString());
    }

    private void saveMovements(ClientSession session, List<Product> inventory, List<StockMovement> changes) {
        if (inventory.size() != changes.size()) {
            throw new IllegalArgumentException("Every stock change requires a product.");
        }
        for (int index = 0; index < changes.size(); index++) {
            StockMovement movement = changes.get(index);
            Product product = inventory.get(index);
            String code = movement.getProductCode();
            if (!code.equals(product.getProductCode())) {
                throw new IllegalArgumentException("Product and movement codes must match.");
            }
            int delta = movement.movementType() == MovementType.ENTRY
                    ? movement.getQuantity() : -movement.getQuantity();
            var filter = Filters.and(Filters.eq("productCode", code),
                    Filters.eq("stock", product.getStock()));
            MongoOperationsRepository.requireMatch(products.updateOne(session, filter,
                    Updates.set("stock", Math.addExact(product.getStock(), delta))).getMatchedCount());
            movements.insertOne(session, OperationDocuments.movement(movement));
        }
    }
}
