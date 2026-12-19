package ec.edu.espe.systemliquorstore.tests;

import ec.edu.espe.systemliquorstore.exception.DataAccessException;
import ec.edu.espe.systemliquorstore.model.*;
import ec.edu.espe.systemliquorstore.persistence.SalesRepository;
import ec.edu.espe.systemliquorstore.service.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

public class ArchitectureTest {
    private static final LocalDate DATE = LocalDate.of(2026, 1, 10);

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void storeOwnsItsCollectionsAndRejectsExternalEdits() {
        List<Product> products = new ArrayList<>();
        products.add(new Product("P1", "Soda", 1, 2, 10, 1));
        StoreData data = new StoreData(products, List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of());
        products.clear();
        assertEquals(1, data.getProducts().size());
        for (List<?> records : List.of(data.getProducts(), data.getMovements(), data.getSuppliers(),
                data.getOrders(), data.getCustomers(), data.getPayments(), data.getSales(), data.getCashRecords())) {
            assertThrows(UnsupportedOperationException.class, records::clear);
        }
    }

    @Test
    public void validatorDetectsOrphanedRecordsAndDuplicates() {
        StoreData data = new StoreData();
        data.addMovement(new StockMovement(1, DATE, "P1", "ENTRY", 2));
        assertFalse(data.isValid());
        data.addProduct(new Product("P1", "Drink", 1, 2, 10, 1));
        assertTrue(data.isValid());
        data.addMovement(new StockMovement(1, DATE, "P1", "EXIT", 1));
        assertFalse(data.isValid());
    }

    @Test
    public void failedSaleWriteLeavesDraftAndStockUntouched() {
        StoreData data = new StoreData();
        var product = new Product("P1", "Drink", 1, 2, 10, 1);
        data.addProduct(product);
        SalesRepository failing = new SalesRepository() {
            public List<Sale> findAll() { return List.of(); }
            public int highestSaleId() { return 0; }

            public void insertCompleted(Sale sale, List<Product> inventory, List<StockMovement> exits) {
                throw new DataAccessException("Write failed", null);
            }

            public void deleteCompleted(Sale sale, List<Product> inventory, List<StockMovement> reversals) {
                fail("Unexpected deletion");
            }
        };
        SaleService sales = new SaleService(data, new ProductService(data), new CustomerService(data), failing, Role.ADMIN);
        Sale draft = sales.createDraftSale(DATE, "OWNER", "CASH", null);
        sales.addProductToSale(draft, "P1", 2);
        draft.confirmAge(DATE.minusYears(18));
        assertThrows(DataAccessException.class, () -> sales.completeSale(draft));
        assertFalse(draft.isCompleted());
        assertEquals(10, product.getStock());
        assertTrue(data.getMovements().isEmpty());
        assertTrue(data.getSales().isEmpty());
    }

    @Test
    public void cartCombinesRepeatedProductsAndProtectsCompletedSale() {
        var app = ApplicationServices.inMemory();
        Product product = new Product("P1", "Drink", 2, 10, 12, 1);
        app.products().addProduct(product);
        SaleCart cart = new SaleCart();
        cart.add(product, 2);
        cart.add(product, 3);
        Sale sale = app.sales().prepareSale(cart, DATE, "OWNER", "CASH", 0, DATE.minusYears(18));
        app.sales().completeSale(sale);
        assertEquals(7, product.getStock());
        assertEquals(1, app.inventory().getMovements().size());
        assertEquals(5, app.inventory().getMovements().get(0).getQuantity());
        assertThrows(IllegalStateException.class, () -> sale.applyDiscount(5));
        assertThrows(IllegalStateException.class, () -> app.sales().completeSale(sale));
        assertTrue(app.invoices().requiresInvoice(sale));
    }

    @Test
    public void everyPdfStrategyAndInvoiceProducesAReadableHeader() throws Exception {
        var app = ApplicationServices.inMemory();
        Product product = new Product("P1", "Drink", 2, 10, 12, 1);
        app.inventory().registerProduct(product, DATE);
        var customer = app.customers().registerCustomer("Alex");
        Sale sale = app.sales().createDraftSale(DATE, "OWNER", "CREDIT", customer.getCustomerId());
        sale.addProduct(product, 3);
        sale.confirmAge(DATE.minusYears(21));
        app.sales().completeSale(sale);
        app.customers().registerPayment(customer.getCustomerId(), DATE, 10);
        app.dailyCash().openCash(DATE, 5);
        app.dailyCash().recordCount(DATE, 15);
        var supplier = app.suppliers().registerSupplier("Supply", "1");
        app.purchaseOrders().registerOrder(supplier.getSupplierId(), DATE, List.of(new PurchaseOrderItem("P1", 1)));
        Path directory = folder.newFolder().toPath();
        for (ReportService.PdfType type : ReportService.PdfType.values()) {
            assertPdf(app.reports().exportPdf(type, directory.toString(), DATE, DATE));
        }
        assertFalse(app.invoices().requiresInvoice(sale));
        var invoices = new InvoiceService(new ec.edu.espe.systemliquorstore.report.InvoicePdf(), directory);
        assertPdf(invoices.generate(sale, customer.getName()));
    }

    private void assertPdf(Path file) throws Exception {
        try (var stream = Files.newInputStream(file)) {
            assertEquals("%PDF-", new String(stream.readNBytes(5), java.nio.charset.StandardCharsets.US_ASCII));
        }
    }
}
