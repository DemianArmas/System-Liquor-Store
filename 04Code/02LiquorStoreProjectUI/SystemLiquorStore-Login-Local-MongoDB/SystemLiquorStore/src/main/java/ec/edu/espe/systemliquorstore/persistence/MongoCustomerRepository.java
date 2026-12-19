package ec.edu.espe.systemliquorstore.persistence;

import com.mongodb.ErrorCategory;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Customer;
import java.util.ArrayList;
import java.util.List;
import org.bson.BsonType;
import org.bson.Document;
import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.gt;
import static com.mongodb.client.model.Filters.or;
import static com.mongodb.client.model.Filters.type;
import static com.mongodb.client.model.Updates.combine;
import static com.mongodb.client.model.Updates.set;
import static com.mongodb.client.model.Updates.unset;

public final class MongoCustomerRepository implements CustomerRepository {
    private final MongoCollection<Document> customers;
    private final MongoCollection<Document> sales;
    private final MongoCollection<Document> payments;

    public MongoCustomerRepository(MongoDatabase database) {
        customers = database.getCollection("customers");
        sales = database.getCollection("sales");
        payments = database.getCollection("customerPayments");
        customers.createIndex(Indexes.ascending("customerId"),
                new IndexOptions().unique(true).name("uq_customer_id"));
        customers.createIndex(Indexes.ascending("cedula"), new IndexOptions().unique(true)
                .name("uq_customer_cedula")
                .partialFilterExpression(and(type("cedula", BsonType.STRING), gt("cedula", ""))));
    }

    public List<Customer> findAll() {
        List<Customer> result = new ArrayList<>();
        for (Document document : customers.find().sort(Indexes.ascending("customerId"))) {
            result.add(new Customer(document.get("customerId", Number.class).intValue(),
                    document.getString("name"), document.getString("cedula")));
        }
        return result;
    }

    @Override
    public int highestCustomerId() {
        return MongoAccess.read(() -> {
            Document last = customers.find().sort(Indexes.descending("customerId"))
                    .projection(new Document("customerId", 1)).first();
            return last == null ? 0 : last.get("customerId", Number.class).intValue();
        });
    }

    @Override
    public void insert(Customer customer) {
        MongoAccess.write(() -> {
            Document document = new Document("customerId", customer.getCustomerId())
                    .append("name", customer.getName());
            if (!customer.getNationalId().isEmpty()) document.append("cedula", customer.getNationalId());
            try {
                customers.insertOne(document);
            } catch (MongoWriteException exception) {
                throw translateDuplicate(exception);
            }
        });
    }

    @Override
    public void update(Customer customer) {
        MongoAccess.write(() -> {
            var nationalId = customer.getNationalId().isEmpty() ? unset("cedula") : set("cedula", customer.getNationalId());
            try {
                var result = customers.updateOne(eq("customerId", customer.getCustomerId()),
                        combine(set("name", customer.getName()), nationalId));
                if (result.getMatchedCount() != 1) {
                    throw new BusinessRuleException("Customer not found in MongoDB.");
                }
            } catch (MongoWriteException exception) {
                throw translateDuplicate(exception);
            }
        });
    }

    @Override
    public void delete(int id) {
        MongoAccess.write(() -> {
            var customer = or(eq("customerId", id), eq("idCliente", id));
            if (sales.find(customer).projection(new Document("_id", 1)).first() != null) {
                throw new BusinessRuleException("Cannot delete a customer with sales.");
            }
            if (payments.find(customer).projection(new Document("_id", 1)).first() != null) {
                throw new BusinessRuleException("Cannot delete a customer with payments.");
            }
            if (customers.deleteOne(eq("customerId", id)).getDeletedCount() != 1) {
                throw new BusinessRuleException("Customer not found in MongoDB.");
            }
        });
    }

    private RuntimeException translateDuplicate(MongoWriteException exception) {
        if (exception.getError().getCategory() != ErrorCategory.DUPLICATE_KEY) return exception;
        if (exception.getError().getMessage().contains("uq_customer_cedula")) {
            return new BusinessRuleException("This national ID is already registered.");
        }
        return new BusinessRuleException("This customer ID already exists. Try again.");
    }

}
