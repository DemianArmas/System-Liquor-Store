package ec.edu.espe.systemliquorstore.persistence;

import ec.edu.espe.systemliquorstore.model.*;
import java.util.List;

public interface SalesRepository {
    List<Sale> findAll();

    int highestSaleId();

    void insertCompleted(Sale sale, List<Product> inventory, List<StockMovement> exits);

    void deleteCompleted(Sale sale, List<Product> inventory, List<StockMovement> reversals);
}
