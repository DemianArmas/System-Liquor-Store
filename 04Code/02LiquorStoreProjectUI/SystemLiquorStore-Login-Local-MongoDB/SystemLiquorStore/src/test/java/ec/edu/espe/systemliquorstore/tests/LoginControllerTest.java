package ec.edu.espe.systemliquorstore.tests;

import ec.edu.espe.systemliquorstore.controller.LoginController;
import ec.edu.espe.systemliquorstore.model.Role;
import ec.edu.espe.systemliquorstore.model.UserAccount;
import ec.edu.espe.systemliquorstore.model.UserAccount.Credentials;
import ec.edu.espe.systemliquorstore.persistence.UserRepository;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import java.security.GeneralSecurityException;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class LoginControllerTest {
    private Role role = Role.SELLER;
    private Credentials credentials;
    private final char[] password = "demo-pass".toCharArray();
    private LoginController controller;
    private boolean roleExists = true;

    @Before
    public void setUp() throws GeneralSecurityException {
        byte[] salt = new byte[16];
        PBEKeySpec spec = new PBEKeySpec(password, salt, 100_000, 256);
        String algorithm = "PBKDF2WithHmacSHA256";
        byte[] hash = SecretKeyFactory.getInstance(algorithm).generateSecret(spec).getEncoded();
        spec.clearPassword();
        credentials = new Credentials(algorithm, Base64.getEncoder().encodeToString(salt),
                Base64.getEncoder().encodeToString(hash), 100_000);
        UserRepository users = new UserRepository() {
            @Override
            public Optional<UserAccount> findByUsername(String username) {
                return "demo".equals(username) ? Optional.of(new UserAccount("demo", role, true, credentials)) : Optional.empty();
            }

            @Override
            public Optional<Role> findRoleById(String roleId) {
                return roleExists ? Optional.ofNullable(Role.fromId(roleId)) : Optional.empty();
            }
        };
        ApplicationServices app = ApplicationServices.inMemory();
        controller = new LoginController(new ApplicationServices(app.products(), app.inventory(), app.suppliers(),
                app.purchaseOrders(), app.sales(), app.customers(), app.dailyCash(), app.reports(), users));
    }

    @Test
    public void returnsOnlyTheAssignedRole() {
        assertEquals(Optional.of("seller"), controller.authenticateRole(" demo ", password));
        role = Role.ADMIN;
        assertEquals(Optional.of("admin"), controller.authenticateRole("demo", password));
    }

    @Test
    public void rejectsMissingOrIncorrectCredentials() {
        assertFalse(controller.authenticate("demo", "incorrect".toCharArray()));
        assertFalse(controller.authenticate("unknown", password));
        assertFalse(controller.authenticate("demo", null));
        assertFalse(controller.authenticate(null, password));
        assertFalse(new LoginController().authenticate("demo", password));
    }

    @Test
    public void rejectsMissingAndUnsupportedRoles() {
        roleExists = false;
        assertFalse(controller.authenticate("demo", password));
        roleExists = true;
        role = Role.fromId("guest");
        assertFalse(controller.authenticate("demo", password));
    }

    @Test
    public void rejectsMalformedAccountData() {
        credentials = new Credentials(credentials.algorithm(), credentials.salt(), "!", 100_000);
        assertFalse(controller.authenticate("demo", password));
        credentials = new Credentials(credentials.algorithm(), null, credentials.hash(), 100_000);
        assertFalse(controller.authenticate("demo", password));
    }
}
