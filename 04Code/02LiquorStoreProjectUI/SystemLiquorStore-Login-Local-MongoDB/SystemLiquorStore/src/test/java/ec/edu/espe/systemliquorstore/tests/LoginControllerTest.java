package ec.edu.espe.systemliquorstore.tests;

import ec.edu.espe.systemliquorstore.controller.LoginController;
import ec.edu.espe.systemliquorstore.persistence.UserRepository;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import java.security.GeneralSecurityException;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.bson.Document;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class LoginControllerTest {
    private final Document account = new Document();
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
        account.append("passwordAlgorithm", algorithm)
                .append("passwordSalt", Base64.getEncoder().encodeToString(salt))
                .append("passwordHash", Base64.getEncoder().encodeToString(hash))
                .append("iterations", 100_000)
                .append("roleId", "seller");
        UserRepository users = new UserRepository() {
            @Override
            public Optional<Document> findByUsername(String username) {
                return "demo".equals(username) ? Optional.of(account) : Optional.empty();
            }

            @Override
            public Optional<Document> findRoleById(String roleId) {
                return roleExists ? Optional.of(new Document("_id", roleId)) : Optional.empty();
            }
        };
        ApplicationServices app = ApplicationServices.inMemory();
        controller = new LoginController(new ApplicationServices(app.store(), app.inventory(), app.suppliers(),
                app.purchaseOrders(), app.sales(), app.customers(), app.dailyCash(), app.reports(), users));
    }

    @Test
    public void returnsOnlyTheAssignedRole() {
        assertEquals(Optional.of("seller"), controller.authenticateRole(" demo ", password));
        account.put("roleId", "admin");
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
        account.put("roleId", "guest");
        assertFalse(controller.authenticate("demo", password));
    }

    @Test
    public void rejectsMalformedAccountData() {
        account.put("passwordHash", "!");
        assertFalse(controller.authenticate("demo", password));
        account.remove("passwordSalt");
        assertFalse(controller.authenticate("demo", password));
    }
}
