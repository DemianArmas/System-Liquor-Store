package ec.edu.espe.systemliquorstore.tests;

import ec.edu.espe.systemliquorstore.model.*;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.service.CustomerService;
import java.time.LocalDate;
import java.util.List;

public final class StoreFixture {
    private StoreFixture() {
    }

    static ApplicationServices services(StoreData data) {
        return ApplicationServices.inMemory(data);
    }

    static void complete(Sale sale, List<Product> products, List<StockMovement> movements) {
        StoreData data = new StoreData();
        products.forEach(data::addProduct);
        movements.forEach(data::addMovement);
        services(data).sales().completeSale(sale);
        movements.addAll(data.getMovements().subList(movements.size(), data.getMovements().size()));
    }

    public static void receive(PurchaseOrder order, List<Product> products, List<StockMovement> movements, LocalDate date) {
        StoreData data = new StoreData();
        products.forEach(data::addProduct);
        movements.forEach(data::addMovement);
        data.addOrder(order);
        services(data).purchaseOrders().receiveOrder(order.getOrderId(), date);
        movements.addAll(data.getMovements().subList(movements.size(), data.getMovements().size()));
    }

    static void registerPayment(Customer customer, CustomerPayment payment, List<Sale> sales, List<CustomerPayment> payments) {
        StoreData data = new StoreData();
        data.addCustomer(customer);
        sales.forEach(data::addSale);
        payments.forEach(data::addPayment);
        payments.add(new CustomerService(data).registerPayment(customer.getCustomerId(), payment));
    }
}
