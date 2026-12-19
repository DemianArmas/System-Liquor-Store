package ec.edu.espe.systemliquorstore.persistence;

import ec.edu.espe.systemliquorstore.model.*;
import java.util.List;
import java.time.LocalDate;

public interface OperationsRepository {
    void load(StoreData data);

    void saveMovement(Product product, int newStock, StockMovement previous, StockMovement next);

    void insertOrder(PurchaseOrder order);

    void updateOrder(PurchaseOrder previous, PurchaseOrder replacement);

    void deleteOrder(PurchaseOrder order);

    void receiveOrder(PurchaseOrder order, LocalDate date, List<Product> affected,
            List<StockMovement> entries);

    void insertPayment(CustomerPayment payment);

    void updatePayment(CustomerPayment previous, CustomerPayment next);

    void deletePayment(CustomerPayment payment);

    void openCash(DailyCashRecord record);

    void addExpense(LocalDate date, CashExpense expense);

    void recordCount(LocalDate date, double amount);
}
