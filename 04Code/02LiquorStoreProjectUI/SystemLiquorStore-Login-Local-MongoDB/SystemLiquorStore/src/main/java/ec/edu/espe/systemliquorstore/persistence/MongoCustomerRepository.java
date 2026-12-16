package ec.edu.espe.systemliquorstore.persistence;

import com.mongodb.ErrorCategory;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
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

public final class MongoCustomerRepository implements AutoCloseable {
    private final MongoClient client;
    private final MongoCollection<Document> customers;
    private final MongoCollection<Document> sales;
    private final MongoCollection<Document> payments;

    public MongoCustomerRepository(String connectionString, String databaseName) {
        client = MongoClients.create(connectionString);
        var database = client.getDatabase(databaseName);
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

    public int highestCustomerId() {
        Document last = customers.find().sort(Indexes.descending("customerId"))
                .projection(new Document("customerId", 1)).first();
        return last == null ? 0 : last.get("customerId", Number.class).intValue();
    }

    public void insert(Customer customer) {
        Document document = new Document("customerId", customer.getCustomerId())
                .append("name", customer.getName());
        if (!customer.getCedula().isEmpty()) document.append("cedula", customer.getCedula());
        try {
            customers.insertOne(document);
        } catch (MongoWriteException exception) {
            throw translateDuplicate(exception);
        }
    }

    public void update(Customer customer) {
        var cedula = customer.getCedula().isEmpty() ? unset("cedula") : set("cedula", customer.getCedula());
        try {
            var result = customers.updateOne(eq("customerId", customer.getCustomerId()),
                    combine(set("name", customer.getName()), cedula));
            if (result.getMatchedCount() != 1) {
                throw new BusinessRuleException("El cliente ya no existe en MongoDB.");
            }
        } catch (MongoWriteException exception) {
            throw translateDuplicate(exception);
        }
    }

    public void delete(int id) {
        var customer = or(eq("customerId", id), eq("idCliente", id));
        if (sales.find(customer).projection(new Document("_id", 1)).first() != null) {
            throw new BusinessRuleException("El cliente tiene ventas registradas y no se puede eliminar.");
        }
        if (payments.find(customer).projection(new Document("_id", 1)).first() != null) {
            throw new BusinessRuleException("El cliente tiene pagos registrados y no se puede eliminar.");
        }
        if (customers.deleteOne(eq("customerId", id)).getDeletedCount() != 1) {
            throw new BusinessRuleException("El cliente ya no existe en MongoDB.");
        }
    }

    private RuntimeException translateDuplicate(MongoWriteException exception) {
        if (exception.getError().getCategory() != ErrorCategory.DUPLICATE_KEY) return exception;
        if (exception.getError().getMessage().contains("uq_customer_cedula")) {
            return new BusinessRuleException("Ya existe un cliente con esa cédula.");
        }
        return new BusinessRuleException("El identificador del cliente ya existe. Vuelve a intentar el registro.");
    }

    @Override
    public void close() {
        client.close();
    }
}
