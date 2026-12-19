package ec.edu.espe.systemliquorstore.persistence;

import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.*;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;
import org.bson.Document;
import org.bson.conversions.Bson;
import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Updates.*;

public final class MongoOperationsRepository implements OperationsRepository {
    private final MongoClient client;
    private final MongoCollection<Document> products;
    private final MongoCollection<Document> movements;
    private final MongoCollection<Document> orders;
    private final MongoCollection<Document> payments;
    private final MongoCollection<Document> cashRecords;

    MongoOperationsRepository(MongoClient client, MongoDatabase database) {
        this.client = client;
        products = database.getCollection("products");
        movements = collection(database, "stockMovements", "movementId");
        orders = collection(database, "purchaseOrders", "orderId");
        payments = collection(database, "customerPayments", "paymentId");
        cashRecords = collection(database, "dailyCashRecords", "date");
    }

    private MongoCollection<Document> collection(MongoDatabase database, String name, String key) {
        MongoCollection<Document> collection = database.getCollection(name);
        collection.createIndex(Indexes.ascending(key), new IndexOptions().unique(true));
        return collection;
    }

    public void load(StoreData data) {
        for (Document record : movements.find().sort(Indexes.ascending("movementId"))) {
            data.addMovement(OperationDocuments.movement(record));
        }
        for (Document record : orders.find().sort(Indexes.ascending("orderId"))) {
            data.addOrder(OperationDocuments.order(record));
        }
        for (Document record : payments.find().sort(Indexes.ascending("paymentId"))) {
            data.addPayment(OperationDocuments.payment(record));
        }
        for (Document record : cashRecords.find().sort(Indexes.ascending("date"))) {
            data.addCashRecord(OperationDocuments.cash(record));
        }
    }

    void transaction(Consumer<ClientSession> changes) {
        try (ClientSession session = client.startSession()) {
            session.withTransaction(() -> {
                changes.accept(session);
                return null;
            });
        }
    }

    static void requireMatch(long count) {
        if (count != 1) {
            throw new BusinessRuleException("The record has changed. Reload the application and try again.");
        }
    }

    void insertMovement(ClientSession session, StockMovement movement) {
        movements.insertOne(session, OperationDocuments.movement(movement));
    }

    void deleteProductMovements(ClientSession session, String code) {
        movements.deleteMany(session, eq("productCode", code));
    }

    private Bson sameDate(String field, LocalDate date) {
        Date start = Date.from(date.atStartOfDay().toInstant(ZoneOffset.UTC));
        Date end = Date.from(date.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC));
        return or(eq(field, date.toString()), and(gte(field, start), lt(field, end)));
    }

    private void changeStock(ClientSession session, Product product, int newStock) {
        Bson filter = and(eq("productCode", product.getProductCode()), eq("stock", product.getStock()));
        requireMatch(products.updateOne(session, filter, set("stock", newStock)).getMatchedCount());
    }

    @Override
    public void saveMovement(Product product, int newStock, StockMovement previous, StockMovement next) {
        MongoAccess.write(() -> {
            transaction(session -> {
                changeStock(session, product, newStock);
                if (previous == null) {
                    insertMovement(session, next);
                } else {
                    Bson filter = and(eq("movementId", previous.getMovementId()),
                            eq("productCode", previous.getProductCode()), eq("quantity", previous.getQuantity()),
                            eq("movementType", previous.getMovementType()), sameDate("date", previous.getDate()),
                            or(eq("source", MovementSource.MANUAL.name()), exists("source", false)));
                    if (next == null) {
                        requireMatch(movements.deleteOne(session, filter).getDeletedCount());
                    } else {
                        requireMatch(movements.replaceOne(session, filter,
                                OperationDocuments.movement(next)).getMatchedCount());
                    }
                }
            });
        });
    }

    @Override
    public void insertOrder(PurchaseOrder order) {
        MongoAccess.write(() -> {
            orders.insertOne(OperationDocuments.order(order));
        });
    }

    private Bson pendingOrder(PurchaseOrder order) {
        return and(eq("orderId", order.getOrderId()), eq("status", OrderStatus.PENDING.name()),
                eq("supplierId", order.getSupplierId()), sameDate("orderDate", order.getOrderDate()),
                eq("items", OperationDocuments.order(order).get("items")));
    }

    @Override
    public void updateOrder(PurchaseOrder previous, PurchaseOrder replacement) {
        MongoAccess.write(() -> {
            requireMatch(orders.replaceOne(pendingOrder(previous),
                    OperationDocuments.order(replacement)).getMatchedCount());
        });
    }

    @Override
    public void deleteOrder(PurchaseOrder order) {
        MongoAccess.write(() -> {
            requireMatch(orders.deleteOne(pendingOrder(order)).getDeletedCount());
        });
    }

    @Override
    public void receiveOrder(PurchaseOrder order, LocalDate date, List<Product> affected,
            List<StockMovement> entries) {
        MongoAccess.write(() -> {
            transaction(session -> {
                requireMatch(orders.updateOne(session, pendingOrder(order),
                        combine(set("status", OrderStatus.RECEIVED.name()), set("receivedDate", date.toString()))).getMatchedCount());
                for (int i = 0; i < entries.size(); i++) {
                    Product product = affected.get(i);
                    StockMovement entry = entries.get(i);
                    changeStock(session, product, Math.addExact(product.getStock(), entry.getQuantity()));
                    insertMovement(session, entry);
                }
            });
        });
    }

    @Override
    public void insertPayment(CustomerPayment payment) {
        MongoAccess.write(() -> {
            payments.insertOne(OperationDocuments.payment(payment));
        });
    }

    private Bson storedPayment(CustomerPayment payment) {
        return and(eq("paymentId", payment.getPaymentId()), eq("customerId", payment.getCustomerId()),
                eq("amount", payment.getAmount()), sameDate("date", payment.getDate()));
    }

    @Override
    public void updatePayment(CustomerPayment previous, CustomerPayment next) {
        MongoAccess.write(() -> {
            requireMatch(payments.replaceOne(storedPayment(previous),
                    OperationDocuments.payment(next)).getMatchedCount());
        });
    }

    @Override
    public void deletePayment(CustomerPayment payment) {
        MongoAccess.write(() -> {
            requireMatch(payments.deleteOne(storedPayment(payment)).getDeletedCount());
        });
    }

    @Override
    public void openCash(DailyCashRecord record) {
        MongoAccess.write(() -> {
            cashRecords.insertOne(OperationDocuments.cash(record));
        });
    }

    @Override
    public void addExpense(LocalDate date, CashExpense expense) {
        MongoAccess.write(() -> {
            requireMatch(cashRecords.updateOne(sameDate("date", date),
                    push("expenses", OperationDocuments.expense(expense))).getMatchedCount());
        });
    }

    @Override
    public void recordCount(LocalDate date, double amount) {
        MongoAccess.write(() -> {
            requireMatch(cashRecords.updateOne(sameDate("date", date),
                    combine(set("countedCash", amount), set("cashCountRecorded", true))).getMatchedCount());
        });
    }
}
