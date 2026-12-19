package ec.edu.espe.systemliquorstore.tests;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.*;
import ec.edu.espe.systemliquorstore.service.*;
import java.time.LocalDate;
import org.junit.Test;
import static org.junit.Assert.*;

public class CatalogServicesTest {
    @Test
    public void productCrud() {
        StoreData data = new StoreData();
        ProductService products = new ProductService(data);
        products.addProduct(new Product("P1", "Vino", 5, 8, 10, 2));

        products.updateProduct("P1", "Vino tinto", 6, 9, 3);

        assertEquals("Vino tinto", products.findProduct("p1").getName());
        assertEquals(9, products.getProducts().get(0).getSellingPrice(), 0.001);
        products.deleteProduct("P1");
        assertTrue(products.getProducts().isEmpty());
    }

    @Test
    public void customerAndSupplierCrud() {
        StoreData data = new StoreData();
        CustomerService customers = new CustomerService(data);
        SupplierService suppliers = new SupplierService(data);
        customers.addCustomer(new Customer(1, "Ana"));
        suppliers.addSupplier(new Supplier(1, "Licores", "0991234567"));

        customers.updateCustomer(1, "Ana Pérez");
        suppliers.updateSupplier(1, "Distribuidora", "0981234567");

        assertEquals("Ana Pérez", customers.findCustomer(1).getName());
        assertEquals("0981234567", suppliers.findSupplier(1).getContact());
        customers.deleteCustomer(1);
        suppliers.deleteSupplier(1);
        assertTrue(customers.getCustomers().isEmpty());
        assertTrue(suppliers.getSuppliers().isEmpty());
    }

    @Test
    public void duplicateCodeDoesNotAddProduct() {
        StoreData data = new StoreData();
        ProductService products = new ProductService(data);
        products.addProduct(new Product("P1", "Vino", 5, 8, 10, 2));

        assertThrows(BusinessRuleException.class,
                () -> products.addProduct(new Product(" p1 ", "Otro vino", 5, 8, 10, 2)));
        assertEquals(1, products.getProducts().size());
    }

    @Test
    public void productAndSupplierWithOrdersCannotBeDeleted() {
        StoreData data = new StoreData();
        ProductService products = new ProductService(data);
        SupplierService suppliers = new SupplierService(data);
        Product product = new Product("P1", "Vino", 5, 8, 10, 2);
        Supplier supplier = new Supplier(1, "Distribuidora", "0991234567");
        products.addProduct(product);
        suppliers.addSupplier(supplier);
        PurchaseOrder order = supplier.createPurchaseOrder(1, LocalDate.parse("2026-10-25"));
        order.addProduct(product, 2);
        data.addOrder(order);

        assertThrows(BusinessRuleException.class, () -> products.deleteProduct("P1"));
        assertThrows(BusinessRuleException.class, () -> suppliers.deleteSupplier(1));
        assertEquals(1, products.getProducts().size());
        assertEquals(1, suppliers.getSuppliers().size());
    }
}
