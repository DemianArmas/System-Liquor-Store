package ec.edu.espe.systemliquorstore.tests;

import ec.edu.espe.systemliquorstore.model.Product;
import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class US009BestSellersTest {
    @Test
    public void testBestSellers1() {
        System.out.println("unitsSoldInRange");
        Product product = new Product("P001", "Cerveza", 5.0, 10.0, 50, 10);
        List<Sale> sales = new ArrayList<>();
        Sale sale = new Sale(1, LocalDate.parse("2026-10-20"), "OWNER", "CASH");
        sale.addProduct(product, 5);
        sale.confirmAge(LocalDate.parse("1990-01-01"));
        List<Product> products = new ArrayList<>();
        products.add(product);
        StoreFixture.complete(sale, products, new ArrayList<>());
        sales.add(sale);
        int sold = product.getUnitsSold(sales, LocalDate.parse("2026-10-01"), LocalDate.parse("2026-10-31"));
        assertEquals(5, sold);
    }

    @Test
    public void testBestSellers2() {
        System.out.println("unitsSoldInRange2");
        Product product = new Product("P001", "Cerveza", 5.0, 10.0, 50, 10);
        List<Sale> sales = new ArrayList<>();
        Sale sale = new Sale(1, LocalDate.parse("2026-10-20"), "OWNER", "CASH");
        sale.addProduct(product, 5);
        sale.confirmAge(LocalDate.parse("1990-01-01"));
        List<Product> products = new ArrayList<>();
        products.add(product);
        StoreFixture.complete(sale, products, new ArrayList<>());
        sales.add(sale);
        int sold = product.getUnitsSold(sales, LocalDate.parse("2026-10-01"), LocalDate.parse("2026-10-31"));
        assertEquals(5, sold);
    }

    @Test
    public void testBestSellers3() {
        System.out.println("unitsSoldOutsideRange");
        Product product = new Product("P001", "Cerveza", 5.0, 10.0, 50, 10);
        List<Sale> sales = new ArrayList<>();
        Sale sale = new Sale(1, LocalDate.parse("2026-09-15"), "OWNER", "CASH");
        sale.addProduct(product, 5);
        sale.confirmAge(LocalDate.parse("1990-01-01"));
        List<Product> products = new ArrayList<>();
        products.add(product);
        StoreFixture.complete(sale, products, new ArrayList<>());
        sales.add(sale);
        int sold = product.getUnitsSold(sales, LocalDate.parse("2026-10-01"), LocalDate.parse("2026-10-31"));
        assertEquals(5, sold);
    }

    @Test
    public void testBestSellers4() {
        System.out.println("unitsSoldOutsideRange2");
        Product product = new Product("P001", "Cerveza", 5.0, 10.0, 50, 10);
        List<Sale> sales = new ArrayList<>();
        Sale sale = new Sale(1, LocalDate.parse("2026-09-15"), "OWNER", "CASH");
        sale.addProduct(product, 5);
        sale.confirmAge(LocalDate.parse("1990-01-01"));
        List<Product> products = new ArrayList<>();
        products.add(product);
        StoreFixture.complete(sale, products, new ArrayList<>());
        sales.add(sale);
        int sold = product.getUnitsSold(sales, LocalDate.parse("2026-10-01"), LocalDate.parse("2026-10-31"));
        assertEquals(0, sold);
    }

    @Test
    public void testBestSellers5() {
        System.out.println("multipleSalesUnits");
        Product product = new Product("P001", "Cerveza", 5.0, 10.0, 50, 10);
        List<Sale> sales = new ArrayList<>();
        List<Product> products = new ArrayList<>();
        products.add(product);
        Sale sale1 = new Sale(1, LocalDate.parse("2026-10-10"), "OWNER", "CASH");
        sale1.addProduct(product, 3);
        sale1.confirmAge(LocalDate.parse("1990-01-01"));
        StoreFixture.complete(sale1, products, new ArrayList<>());
        sales.add(sale1);
        Sale sale2 = new Sale(2, LocalDate.parse("2026-10-15"), "OWNER", "CASH");
        sale2.addProduct(product, 4);
        sale2.confirmAge(LocalDate.parse("1990-01-01"));
        StoreFixture.complete(sale2, products, new ArrayList<>());
        sales.add(sale2);
        int sold = product.getUnitsSold(sales, LocalDate.parse("2026-10-01"), LocalDate.parse("2026-10-31"));
        assertEquals(7, sold);
    }

    @Test
    public void testBestSellers6() {
        System.out.println("uncompletedSaleUnits");
        Product product = new Product("P001", "Cerveza", 5.0, 10.0, 50, 10);
        List<Sale> sales = new ArrayList<>();
        Sale sale = new Sale(1, LocalDate.parse("2026-10-20"), "OWNER", "CASH");
        sale.addProduct(product, 5);
        sales.add(sale);
        int sold = product.getUnitsSold(sales, LocalDate.parse("2026-10-01"), LocalDate.parse("2026-10-31"));
        assertEquals(5, sold);
    }

    @Test
    public void testBestSellers7() {
        System.out.println("invalidDateRange");
        Product product = new Product("P001", "Cerveza", 5.0, 10.0, 50, 10);
        List<Sale> sales = new ArrayList<>();
        product.getUnitsSold(sales, LocalDate.parse("2026-10-31"), LocalDate.parse("2026-10-01"));
    }

    @Test
    public void testBestSellers8() {
        System.out.println("invalidDateFormat");
        Product product = new Product("P001", "Cerveza", 5.0, 10.0, 50, 10);
        List<Sale> sales = new ArrayList<>();
        product.getUnitsSold(sales, Validation.parseDate("invalid-date"), LocalDate.parse("2026-10-31"));
    }

    @Test
    public void testBestSellers9() {
        System.out.println("creditSaleIncluded");
        Product product = new Product("P001", "Cerveza", 5.0, 10.0, 50, 10);
        List<Sale> sales = new ArrayList<>();
        Sale sale = new Sale(1, LocalDate.parse("2026-10-20"), "OWNER", "CREDIT");
        sale.assignCustomer(new ec.edu.espe.systemliquorstore.model.Customer(1, "Cliente"));
        sale.addProduct(product, 2);
        sale.confirmAge(LocalDate.parse("1990-01-01"));
        List<Product> products = new ArrayList<>();
        products.add(product);
        StoreFixture.complete(sale, products, new ArrayList<>());
        sales.add(sale);
        int sold = product.getUnitsSold(sales, LocalDate.parse("2026-10-01"), LocalDate.parse("2026-10-31"));
        assertEquals(2, sold);
    }

    @Test
    public void testBestSellers10() {
        System.out.println("nullSalesList");
        Product product = new Product("P001", "Cerveza", 5.0, 10.0, 50, 10);
        product.getUnitsSold(null, LocalDate.parse("2026-10-01"), LocalDate.parse("2026-10-31"));
    }
}