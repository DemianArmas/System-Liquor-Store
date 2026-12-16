package ec.edu.espe.systemliquorstore.persistence;

import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.SaleItem;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.bson.Document;

public final class MongoSalesRepository implements AutoCloseable {
    private final MongoClient client;
    private final MongoCollection<Document> sales;
    private final MongoCollection<Document> saleItems;
    private final MongoCollection<Document> products;

    public MongoSalesRepository(String connectionString, String databaseName) {
        if (connectionString == null || connectionString.isBlank()) {
            throw new IllegalArgumentException("Configure la variable de entorno MONGODB_URI.");
        }
        client = MongoClients.create(connectionString);
        MongoDatabase database = client.getDatabase(databaseName);
        sales = database.getCollection("sales");
        saleItems = database.getCollection("saleItems");
        products = database.getCollection("products");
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
                throw new IllegalStateException("La venta " + id
                        + " en Atlas no coincide con sus detalles. Revise el arreglo detalles del documento"
                        + " o sus registros en saleItems.", e);
            }
        }
        return result;
    }

    public int highestSaleId() {
        int highest = 0;
        for (Document document : sales.find().projection(new Document("saleId", 1).append("idVenta", 1))) {
            highest = Math.max(highest, integer(document, "saleId", "idVenta"));
        }
        return highest;
    }

    public void insertCompleted(Sale sale, List<Product> updatedProducts) {
        if (sale == null || !sale.isCompleted() || !sale.isValid() || updatedProducts == null) {
            throw new IllegalArgumentException("Solo se pueden guardar ventas completas y válidas.");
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
            session.startTransaction();
            try {
                for (SaleItem item : sale.getItems()) {
                    Product product = updatedProducts.stream()
                            .filter(p -> p.getProductCode().equalsIgnoreCase(item.getProductCode()))
                            .findFirst().orElseThrow(() -> new IllegalStateException(
                                    "No se encontró el producto vendido " + item.getProductCode() + "."));
                    var result = products.updateOne(session,
                            Filters.eq("productCode", product.getProductCode()),
                            Updates.set("stock", product.getStock()));
                    if (result.getMatchedCount() != 1) {
                        throw new IllegalStateException("El producto " + product.getProductCode()
                                + " ya no existe en MongoDB.");
                    }
                }
                sales.insertOne(session, header);
                saleItems.insertMany(session, lines);
                session.commitTransaction();
            } catch (RuntimeException e) {
                session.abortTransaction();
                throw e;
            }
        }
    }

    public void deleteCompleted(Sale sale, List<Product> restoredProducts) {
        if (sale == null || !sale.isCompleted() || restoredProducts == null) {
            throw new IllegalArgumentException("Seleccione una venta completada para eliminar.");
        }
        int id = sale.getSaleId();
        try (ClientSession session = client.startSession()) {
            session.startTransaction();
            try {
                for (SaleItem item : sale.getItems()) {
                    Product product = restoredProducts.stream()
                            .filter(p -> p.getProductCode().equalsIgnoreCase(item.getProductCode()))
                            .findFirst().orElseThrow(() -> new IllegalStateException(
                                    "No se encontró el producto " + item.getProductCode()
                                    + " para devolver sus unidades al inventario."));
                    var result = products.updateOne(session,
                            Filters.eq("productCode", product.getProductCode()),
                            Updates.set("stock", product.getStock()));
                    if (result.getMatchedCount() != 1) {
                        throw new IllegalStateException("No se pudo actualizar el inventario de "
                                + product.getProductCode() + ".");
                    }
                }
                DeleteResult deleted = sales.deleteOne(session, Filters.or(
                        Filters.eq("saleId", id), Filters.eq("idVenta", id)));
                if (deleted.getDeletedCount() != 1) {
                    throw new IllegalStateException("La venta " + id + " ya no existe en MongoDB.");
                }
                saleItems.deleteMany(session, Filters.or(
                        Filters.eq("saleId", id), Filters.eq("idVenta", id)));
                session.commitTransaction();
            } catch (RuntimeException e) {
                session.abortTransaction();
                throw e;
            }
        }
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

    @Override public void close() { client.close(); }
}
