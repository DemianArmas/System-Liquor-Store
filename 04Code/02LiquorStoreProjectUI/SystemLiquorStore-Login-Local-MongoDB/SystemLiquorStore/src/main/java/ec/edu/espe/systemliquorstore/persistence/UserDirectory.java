package ec.edu.espe.systemliquorstore.persistence;

import ec.edu.espe.systemliquorstore.model.Role;
import ec.edu.espe.systemliquorstore.model.UserAccount;
import java.util.List;

public interface UserDirectory extends UserRepository {
    List<UserAccount> listAccounts();
    void insertAccount(UserAccount account);
    void updateAccount(String original, String username, Role role, UserAccount.Credentials password);
    void setActive(String username, boolean active);
}
