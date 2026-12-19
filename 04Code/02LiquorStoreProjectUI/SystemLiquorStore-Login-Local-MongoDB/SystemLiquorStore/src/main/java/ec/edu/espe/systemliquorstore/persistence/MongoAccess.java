package ec.edu.espe.systemliquorstore.persistence;

import com.mongodb.MongoException;
import ec.edu.espe.systemliquorstore.exception.DataAccessException;
import java.util.function.Supplier;

final class MongoAccess {
    private MongoAccess() {
    }

    static <T> T read(Supplier<T> query) {
        try {
            return query.get();
        } catch (MongoException exception) {
            throw translate(exception);
        }
    }

    static void write(Runnable operation) {
        try {
            operation.run();
        } catch (MongoException exception) {
            throw translate(exception);
        }
    }

    private static DataAccessException translate(MongoException exception) {
        String message = exception.getCode() == 11000
                ? "That record already exists. Check the identifier and try again."
                : "Database operation failed. Reload the application before retrying.";
        return new DataAccessException(message, exception);
    }
}
