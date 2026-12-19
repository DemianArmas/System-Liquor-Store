package ec.edu.espe.systemliquorstore.persistence;

import ec.edu.espe.systemliquorstore.model.*;
import java.util.List;

public interface SupplierRepository {
    List<Supplier> findAll();

    void insert(Supplier supplier);

    void update(Supplier supplier);

    void delete(int id);
}
