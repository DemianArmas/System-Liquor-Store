package ec.edu.espe.systemliquorstore.tests;

import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.PurchaseOrderItem;
import ec.edu.espe.systemliquorstore.model.StoreData;
import ec.edu.espe.systemliquorstore.persistence.OperationsRepository;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.service.PurchaseOrderService;
import java.time.LocalDate;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class OperationsCrudTest {
    private static final LocalDate DATE = LocalDate.of(2026, 1, 1);
    private static final LocalDate NEXT_DAY = DATE.plusDays(1);
    private final ApplicationServices services = ApplicationServices.inMemory();
    private final Product product = new Product("P1", "Drink", 2, 5, 10, 2);

    @Before
    public void setUp() {
        services.inventory().registerProduct(product, DATE);
    }

    @Test
    public void replacingAnEntryWithAnExitAndDeletingItRestoresStock() {
        var inventory = services.inventory();
        inventory.registerEntry("P1", 4, DATE);
        inventory.updateMovement(2, NEXT_DAY, "EXIT", 3);
        assertEquals(7, product.getStock());
        assertEquals(NEXT_DAY, inventory.findMovement(2).getDate());
        inventory.deleteMovement(2);
        assertEquals(10, product.getStock());
        assertEquals(1, inventory.getMovements().size());
        assertThrows(IllegalStateException.class, () -> inventory.deleteMovement(1));
    }

    @Test
    public void correctionCannotProduceNegativeStock() {
        var inventory = services.inventory();
        inventory.registerEntry("P1", 5, DATE);
        inventory.registerExit("P1", 14, NEXT_DAY);
        assertThrows(IllegalArgumentException.class, () -> inventory.deleteMovement(2));
        assertThrows(IllegalArgumentException.class, () -> inventory.updateMovement(2, DATE, "ENTRY", 3));
        assertEquals(5, inventory.findMovement(2).getQuantity());
        assertEquals(1, product.getStock());
    }

    @Test
    public void editedOrderReceivesOnlyCorrectedItemsOnce() {
        var orders = services.purchaseOrders();
        int first = services.suppliers().registerSupplier("First", "1").getSupplierId();
        int second = services.suppliers().registerSupplier("Second", "2").getSupplierId();
        var order = orders.registerOrder(first, DATE, List.of(new PurchaseOrderItem("P1", 8)));
        int id = order.getOrderId();
        var edited = orders.updateOrder(id, second, NEXT_DAY, List.of(new PurchaseOrderItem("P1", 3)));
        assertEquals(second, edited.getSupplierId());
        assertEquals(NEXT_DAY, edited.getOrderDate());
        assertThrows(IllegalArgumentException.class, () -> orders.receiveOrder(id, DATE));
        orders.receiveOrder(id, NEXT_DAY);
        assertEquals(NEXT_DAY, orders.findOrder(id).getReceivedDate());
        assertEquals(13, product.getStock());
        assertThrows(IllegalStateException.class, () -> orders.receiveOrder(id, NEXT_DAY));
        assertThrows(IllegalStateException.class, () -> orders.deleteOrder(id));
        assertThrows(IllegalStateException.class, () -> orders.updateOrder(id, first, DATE, order.getItems()));
        assertThrows(IllegalStateException.class, () -> services.inventory().deleteMovement(2));
        assertEquals(13, product.getStock());
    }

    @Test
    public void deletingPendingOrderReleasesSupplierAndProduct() {
        int supplierId = services.suppliers().registerSupplier("First", "1").getSupplierId();
        var order = services.purchaseOrders().registerOrder(supplierId, DATE, List.of(new PurchaseOrderItem("P1", 8)));
        services.purchaseOrders().deleteOrder(order.getOrderId());
        services.suppliers().deleteSupplier(supplierId);
        services.products().deleteProduct("P1");
        assertTrue(services.purchaseOrders().getOrders().isEmpty());
        assertTrue(services.inventory().getMovements().isEmpty());
    }

    @Test
    public void failedReceiptWriteLeavesOrderAndInventoryUnchanged() {
        int supplierId = services.suppliers().registerSupplier("First", "1").getSupplierId();
        var order = services.purchaseOrders().registerOrder(supplierId, DATE, List.of(new PurchaseOrderItem("P1", 8)));
        StoreData data = new StoreData();
        data.addProduct(product);
        data.addOrder(order);
        OperationsRepository failing = (OperationsRepository) java.lang.reflect.Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{OperationsRepository.class},
                (proxy, method, args) -> { throw new IllegalStateException("Write failed"); });
        var orders = new PurchaseOrderService(data, services.products(), services.suppliers(), failing);
        assertThrows(IllegalStateException.class, () -> orders.receiveOrder(order.getOrderId(), DATE));
        assertTrue(order.isPending());
        assertNull(order.getReceivedDate());
        assertEquals(10, product.getStock());
        assertTrue(data.getMovements().isEmpty());
    }

    @Test
    public void correctingAndRemovingPaymentsRecalculatesBalanceAndDailyCash() {
        var customers = services.customers();
        int customerId = customers.registerCustomer("Alex Smith").getCustomerId();
        var sale = services.sales().createDraftSale(DATE, "OWNER", "CREDIT", customerId);
        services.sales().addProductToSale(sale, "P1", 2);
        sale.confirmAge(LocalDate.of(1990, 1, 1));
        services.sales().completeSale(sale);
        var cash = services.dailyCash();
        cash.openCash(DATE, 20);
        cash.openCash(NEXT_DAY, 30);
        int paymentId = customers.registerPayment(customerId, DATE, 6).getPaymentId();
        assertEquals(26, cash.calculateExpectedCash(DATE), 0.001);
        customers.updatePayment(paymentId, NEXT_DAY, 9);
        assertEquals(1, customers.getOutstandingBalance(customerId), 0.001);
        assertEquals(20, cash.calculateExpectedCash(DATE), 0.001);
        assertEquals(39, cash.calculateExpectedCash(NEXT_DAY), 0.001);
        assertThrows(IllegalArgumentException.class, () -> customers.updatePayment(paymentId, DATE, 11));
        assertEquals(9, customers.findPayment(paymentId).getAmount(), 0.001);
        customers.deletePayment(paymentId);
        assertEquals(10, customers.getOutstandingBalance(customerId), 0.001);
        assertEquals(30, cash.calculateExpectedCash(NEXT_DAY), 0.001);
    }
}
