package ec.edu.espe.systemliquorstore.persistence;

import ec.edu.espe.systemliquorstore.model.Role;
import ec.edu.espe.systemliquorstore.model.UserAccount;
import java.util.Optional;

public interface UserRepository {
    Optional<UserAccount> findByUsername(String username);
    Optional<Role> findRoleById(String roleId);
}
