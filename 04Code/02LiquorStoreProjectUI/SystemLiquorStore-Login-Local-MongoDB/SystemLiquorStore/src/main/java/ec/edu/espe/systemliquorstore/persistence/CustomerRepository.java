package ec.edu.espe.systemliquorstore.persistence;

import ec.edu.espe.systemliquorstore.model.*;
import java.util.List;

public interface CustomerRepository {
    List<Customer> findAll();

    int highestCustomerId();

    void insert(Customer customer);

    void update(Customer customer);

    void delete(int id);
}
