package ec.edu.espe.systemliquorstore.persistence;

import ec.edu.espe.systemliquorstore.model.*;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;
import org.bson.Document;

final class OperationDocuments {
    private OperationDocuments() {
    }

    static LocalDate date(Document record, String key) {
        Object value = record.get(key);
        if (value instanceof Date timestamp) {
            return timestamp.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
        }
        return LocalDate.parse(record.getString(key));
    }

    static Document movement(StockMovement movement) {
        return new Document("movementId", movement.getMovementId())
                .append("productCode", movement.getProductCode())
                .append("date", movement.getDate().toString())
                .append("movementType", movement.getMovementType())
                .append("quantity", movement.getQuantity())
                .append("source", movement.getSource())
                .append("sourceId", movement.getSourceId());
    }

    static StockMovement movement(Document record) {
        return new StockMovement(integer(record, "movementId"), date(record, "date"),
                record.getString("productCode"), record.getString("movementType"),
                integer(record, "quantity"), record.get("source", MovementSource.MANUAL.name()),
                record.containsKey("sourceId") ? integer(record, "sourceId") : 0);
    }

    static Document payment(CustomerPayment payment) {
        return new Document("paymentId", payment.getPaymentId())
                .append("customerId", payment.getCustomerId())
                .append("date", payment.getDate().toString())
                .append("amount", payment.getAmount());
    }

    static CustomerPayment payment(Document record) {
        return new CustomerPayment(integer(record, "paymentId"), integer(record, "customerId"),
                date(record, "date"), amount(record, "amount"));
    }

    static Document order(PurchaseOrder order) {
        List<Document> items = order.getItems().stream()
                .map(item -> new Document("productCode", item.getProductCode())
                        .append("quantity", item.getQuantity())).toList();
        return new Document("orderId", order.getOrderId())
                .append("supplierId", order.getSupplierId())
                .append("orderDate", order.getOrderDate().toString())
                .append("status", order.getStatus())
                .append("receivedDate", order.isPending() ? null : order.getReceivedDate().toString())
                .append("items", items);
    }

    static PurchaseOrder order(Document record) {
        List<PurchaseOrderItem> items = record.getList("items", Document.class).stream()
                .map(item -> new PurchaseOrderItem(item.getString("productCode"), integer(item, "quantity")))
                .toList();
        return PurchaseOrder.restore(integer(record, "orderId"), integer(record, "supplierId"),
                date(record, "orderDate"), items, record.getString("status"),
                record.get("receivedDate") == null ? null : date(record, "receivedDate"));
    }

    static Document cash(DailyCashRecord record) {
        return new Document("date", record.getDate().toString())
                .append("openingCash", record.getOpeningCash())
                .append("expenses", record.getExpenses().stream().map(OperationDocuments::expense).toList())
                .append("countedCash", record.getCountedCash())
                .append("cashCountRecorded", record.isCashCountRecorded());
    }

    static Document expense(CashExpense expense) {
        return new Document("description", expense.getDescription()).append("amount", expense.getAmount());
    }

    static DailyCashRecord cash(Document record) {
        DailyCashRecord cash = new DailyCashRecord(date(record, "date"), amount(record, "openingCash"));
        for (Document expense : record.getList("expenses", Document.class, List.of())) {
            cash.addExpense(expense.getString("description"), amount(expense, "amount"));
        }
        if (record.getBoolean("cashCountRecorded", false)) {
            cash.recordCount(amount(record, "countedCash"));
        }
        return cash;
    }

    private static int integer(Document record, String key) {
        return Math.toIntExact(record.get(key, Number.class).longValue());
    }

    private static double amount(Document record, String key) {
        return record.get(key, Number.class).doubleValue();
    }
}
