package ec.edu.espe.systemliquorstore.persistence;

import ec.edu.espe.systemliquorstore.model.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;
import org.junit.Test;
import static org.junit.Assert.*;

public class OperationDocumentsTest {
    private static final LocalDate DATE = LocalDate.of(2026, 1, 1);

    private Document roundTrip(Document document) {
        return Document.parse(document.toJson());
    }

    @Test
    public void cashRetainsExpensesAndDistinguishesZeroCountFromNoCount() {
        var cash = new DailyCashRecord(DATE, 50);
        cash.addExpense("Delivery", 5.75);
        assertFalse(OperationDocuments.cash(roundTrip(OperationDocuments.cash(cash))).isCashCountRecorded());
        cash.recordCount(0);
        var restored = OperationDocuments.cash(roundTrip(OperationDocuments.cash(cash)));
        assertEquals(DATE, restored.getDate());
        assertEquals(50, restored.getOpeningCash(), 0.001);
        assertEquals(5.75, restored.getTotalExpenses(), 0.001);
        assertEquals("Delivery", restored.getExpenses().get(0).getDescription());
        assertTrue(restored.isCashCountRecorded());
        assertEquals(0, restored.getCountedCash(), 0.001);
    }

    @Test
    public void orderAndMovementRetainReceiptWithoutApplyingStockTwice() {
        Product product = new Product("P1", "Drink", 2, 5, 7, 2);
        var order = new PurchaseOrder(3, 5, DATE);
        order.addProduct(product, 4);
        var pending = OperationDocuments.order(roundTrip(OperationDocuments.order(order)));
        assertTrue(pending.isPending());
        List<StockMovement> movements = new ArrayList<>();
        ec.edu.espe.systemliquorstore.tests.StoreFixture.receive(pending, List.of(product), movements, DATE.plusDays(1));
        var restored = OperationDocuments.order(roundTrip(OperationDocuments.order(pending)));
        var movement = OperationDocuments.movement(roundTrip(OperationDocuments.movement(movements.get(0))));
        assertEquals(5, restored.getSupplierId());
        assertEquals(4, restored.getItems().get(0).getQuantity());
        assertEquals(DATE.plusDays(1), restored.getReceivedDate());
        assertEquals("RECEIVED", restored.getStatus());
        assertEquals("ORDER", movement.getSource());
        assertEquals(restored.getOrderId(), movement.getSourceId());
        assertFalse(movement.isManual());
        assertEquals(11, product.getStock());
    }

    @Test
    public void paymentRetainsIdentityDateAndAmount() {
        var payment = new CustomerPayment(3, 9, DATE, 7.25);
        var restored = OperationDocuments.payment(roundTrip(OperationDocuments.payment(payment)));
        assertEquals(3, restored.getPaymentId());
        assertEquals(9, restored.getCustomerId());
        assertEquals(DATE, restored.getDate());
        assertEquals(7.25, restored.getAmount(), 0.001);
    }
}
