package ec.edu.espe.systemliquorstore.tests;

import ec.edu.espe.systemliquorstore.model.Customer;
import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.PurchaseOrderItem;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.model.Supplier;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import java.time.LocalDate;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class GuiServicesTest {
    private static final LocalDate DATE = LocalDate.parse("2026-01-10");
    private ApplicationServices services;

    @Before
    public void createServices() {
        services = ApplicationServices.inMemory();
        services.inventory().registerProduct(new Product("a1", "Ron", 5, 7, 3, 2), DATE);
    }

    @Test
    public void registeringProductRecordsInitialEntry() {
        assertEquals(1, services.inventory().getMovements().size());
    }

    @Test
    public void rejectedExitChangesNothing() {
        assertThrows(IllegalArgumentException.class,
                () -> services.inventory().registerExit("A1", 4, DATE));
        assertEquals(3, services.products().findProduct("A1").getStock());
        assertEquals(1, services.inventory().getMovements().size());
    }

    @Test
    public void exitToMinimumRaisesAlert() {
        services.inventory().registerExit("A1", 1, DATE);
        assertEquals(1, services.inventory().getLowStockProducts().size());
    }

    @Test
    public void receivedOrderIncreasesStockOnlyOnce() {
        Supplier supplier = services.suppliers().registerSupplier("BEES", "0900000000");
        services.purchaseOrders().registerOrder(
                supplier.getSupplierId(), DATE, List.of(new PurchaseOrderItem("A1", 5)));
        services.purchaseOrders().receiveOrder(1, DATE);
        assertThrows(IllegalStateException.class,
                () -> services.purchaseOrders().receiveOrder(1, DATE));
        assertEquals(8, services.products().findProduct("A1").getStock());
    }

    @Test
    public void emptyOrderIsRejected() {
        Supplier supplier = services.suppliers().registerSupplier("BEES", "0900000000");
        assertThrows(IllegalStateException.class, () -> services.purchaseOrders()
                .registerOrder(supplier.getSupplierId(), DATE, List.of()));
    }

    @Test
    public void deletedSupplierIdentifierIsNotReused() {
        int firstId = services.suppliers().registerSupplier("A", "1").getSupplierId();
        services.suppliers().deleteSupplier(firstId);
        assertEquals(firstId + 1, services.suppliers().registerSupplier("B", "2").getSupplierId());
    }

    @Test
    public void sellerRegistersCashAndCreditAsEmployee() {
        var seller = services.withRole("seller").sales();
        var customer = services.customers().registerCustomer("Cliente de prueba");
        Sale cash = seller.createDraftSale(DATE, "OWNER", "CASH", null);
        Sale credit = seller.createDraftSale(DATE, "OWNER", "CREDIT", customer.getCustomerId());
        assertEquals("EMPLOYEE", cash.getSeller());
        assertEquals("EMPLOYEE", credit.getSeller());
        assertThrows(IllegalStateException.class,
                () -> seller.completeSale(new Sale(1, DATE, "OWNER", "CASH")));
    }

    @Test
    public void onlyAdministratorCanDeleteSaleAndRestoreStock() {
        var seller = services.withRole("seller").sales();
        Sale sale = seller.createDraftSale(DATE, "OWNER", "CASH", null);
        seller.addProductToSale(sale, "A1", 1);
        sale.confirmAge(LocalDate.parse("2000-01-01"));
        seller.completeSale(sale);

        assertThrows(IllegalStateException.class, () -> seller.deleteSale(sale.getSaleId()));
        assertThrows(IllegalStateException.class, () -> services.sales().deleteSale(sale.getSaleId()));
        assertEquals(2, services.products().findProduct("A1").getStock());
        assertEquals("EMPLOYEE", services.sales().findSale(sale.getSaleId()).getSeller());
        services.withRole("admin").sales().deleteSale(sale.getSaleId());
        assertEquals(3, services.products().findProduct("A1").getStock());
        assertEquals(0, services.sales().getCompletedSales().size());
    }

    @Test
    public void saleAndDailyCashAndCustomerCreditWorkEndToEnd() {
        Customer customer = services.customers().registerCustomer("Juan Pérez");
        services.dailyCash().openCash(DATE, 20.0);

        Sale cashSale = services.sales().createDraftSale(DATE, "OWNER", "CASH", null);
        services.sales().addProductToSale(cashSale, "A1", 1);
        cashSale.confirmAge(LocalDate.parse("2000-01-01"));
        services.sales().completeSale(cashSale);

        Sale creditSale = services.sales().createDraftSale(DATE, "EMPLOYEE", "CREDIT", customer.getCustomerId());
        services.sales().addProductToSale(creditSale, "A1", 1);
        creditSale.confirmAge(LocalDate.parse("1998-05-15"));
        services.sales().completeSale(creditSale);

        assertEquals(7.0, services.customers().getOutstandingBalance(customer.getCustomerId()), 0.001);
        services.customers().registerPayment(customer.getCustomerId(), DATE, 3.0);
        assertEquals(4.0, services.customers().getOutstandingBalance(customer.getCustomerId()), 0.001);

        services.dailyCash().addExpense(DATE, "Hielo", 2.0);
        assertEquals(28.0, services.dailyCash().calculateExpectedCash(DATE), 0.001);
        services.dailyCash().recordCount(DATE, 28.0);
        assertEquals(0.0, services.dailyCash().calculateDifference(DATE), 0.001);
        assertEquals(2, services.reports().summarizePeriod(DATE, DATE).salesCount());
    }
}
