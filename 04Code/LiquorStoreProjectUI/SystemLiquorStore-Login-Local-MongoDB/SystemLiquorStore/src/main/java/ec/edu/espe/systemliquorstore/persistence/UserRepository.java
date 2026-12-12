package ec.edu.espe.systemliquorstore.persistence;

import java.util.Optional;
import org.bson.Document;

public interface UserRepository {
    Optional<Document> findByUsername(String username);

    Optional<Document> findRoleById(String roleId);
}
