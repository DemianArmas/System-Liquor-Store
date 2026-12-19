package ec.edu.espe.systemliquorstore.persistence;

import ec.edu.espe.systemliquorstore.model.*;
import java.util.List;

public interface ProductRepository {
    List<Product> findAll();

    void update(Product product);

    void delete(String code);

    void insert(Product product, StockMovement initial);
}
