package ec.edu.espe.systemliquorstore.tests;

import ec.edu.espe.systemliquorstore.controller.LoginController;
import ec.edu.espe.systemliquorstore.model.Role;
import ec.edu.espe.systemliquorstore.model.UserAccount;
import ec.edu.espe.systemliquorstore.model.UserAccount.Credentials;
import ec.edu.espe.systemliquorstore.persistence.UserDirectory;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.service.UserService;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class UserCrudTest {
    private ApplicationServices administrator;
    private UserService users;
    private LoginController login;

    @Before
    public void setUp() {
        var app = ApplicationServices.inMemory();
        var directory = new TestDirectory();
        directory.insertAccount(new UserAccount("owner", Role.ADMIN, true, null));
        administrator = new ApplicationServices(app.products(), app.inventory(), app.suppliers(),
                app.purchaseOrders(), app.sales(), app.customers(), app.dailyCash(), app.reports(),
                directory).withAccount("admin", "owner");
        users = new UserService(administrator);
        login = new LoginController(administrator);
    }

    @Test
    public void renamedUserCanSignInWithNewRoleAndPasswordOnlyWhileActive() {
        users.createUser("alex", "seller", "first".toCharArray());
        assertEquals(2, users.listUsers().size());
        assertEquals("seller", login.authenticateRole("alex", "first".toCharArray()).orElseThrow());
        users.updateUser("alex", "sam", "admin", "second".toCharArray());
        assertFalse(login.authenticate("alex", "first".toCharArray()));
        assertFalse(login.authenticate("sam", "first".toCharArray()));
        assertEquals("admin", login.authenticateRole("sam", "second".toCharArray()).orElseThrow());
        users.setActive("sam", false);
        assertFalse(login.authenticate("sam", "second".toCharArray()));
        users.setActive("sam", true);
        users.updateUser("sam", "sam", "seller", new char[0]);
        assertEquals("seller", login.authenticateRole("sam", "second".toCharArray()).orElseThrow());
    }

    @Test
    public void rejectsDuplicateNamesInvalidAccountsAndLossOfOwnAccess() {
        assertThrows(IllegalStateException.class, () -> users.createUser(" owner ", "seller", "test".toCharArray()));
        assertThrows(IllegalArgumentException.class, () -> users.createUser("sam", "seller", new char[0]));
        assertThrows(IllegalStateException.class, () -> users.setActive("owner", false));
        assertThrows(IllegalStateException.class, () -> users.updateUser("owner", "owner", "seller", null));
        assertThrows(IllegalStateException.class, () -> new UserService(administrator.withAccount("seller", "sam")));
        assertEquals(1, users.listUsers().size());
    }

    private static class TestDirectory implements UserDirectory {
        private final List<UserAccount> accounts = new ArrayList<>();

        public Optional<UserAccount> findByUsername(String username) {
            return accounts.stream().filter(account -> username.equals(account.username())).findFirst();
        }

        public Optional<Role> findRoleById(String roleId) {
            return Optional.ofNullable(Role.fromId(roleId));
        }

        public List<UserAccount> listAccounts() {
            return List.copyOf(accounts);
        }

        public void insertAccount(UserAccount account) {
            accounts.add(account);
        }

        public void updateAccount(String original, String username, Role role, Credentials password) {
            var user = findByUsername(original).orElseThrow();
            accounts.set(accounts.indexOf(user), new UserAccount(username, role, user.active(),
                    password == null ? user.credentials() : password));
        }

        public void setActive(String username, boolean active) {
            var user = findByUsername(username).orElseThrow();
            accounts.set(accounts.indexOf(user), new UserAccount(username, user.role(), active, user.credentials()));
        }
    }
}
