package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.model.Role;
import ec.edu.espe.systemliquorstore.model.UserAccount;
import ec.edu.espe.systemliquorstore.model.UserAccount.Credentials;
import ec.edu.espe.systemliquorstore.persistence.UserDirectory;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class UserService {
    private static final int ITERATIONS = 600_000;
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private final UserDirectory directory;
    private final String currentUsername;

    public record Account(String username, String role, boolean active) {
    }

    public UserService(ApplicationServices services) {
        if (!services.isAdministrator() || services.username() == null
                || !(services.users() instanceof UserDirectory users)) {
            throw new BusinessRuleException("Administrator access required.");
        }
        directory = users;
        currentUsername = services.username();
    }

    private void requireAdministrator() {
        directory.findByUsername(currentUsername)
                .filter(user -> user.role() == Role.ADMIN && user.active())
                .orElseThrow(() -> new BusinessRuleException("Administrator access required."));
    }

    public List<Account> listUsers() {
        requireAdministrator();
        return directory.listAccounts().stream().map(user -> new Account(user.username(),
                user.role() == null ? "Unassigned" : user.role().id(), user.active())).toList();
    }

    public void createUser(String username, String role, char[] password) {
        requireAdministrator();
        String name = validateName(null, username);
        directory.insertAccount(new UserAccount(name, requireRole(role), true, encodePassword(password)));
    }

    public void updateUser(String original, String username, String role, char[] password) {
        requireAdministrator();
        Role requested = requireRole(role);
        if (currentUsername.equals(original) && requested != Role.ADMIN) {
            throw new BusinessRuleException("You cannot remove your own administrator role.");
        }
        String name = validateName(original, username);
        Credentials credentials = password == null || password.length == 0 ? null : encodePassword(password);
        directory.updateAccount(original, name, requested, credentials);
    }

    public void setActive(String username, boolean active) {
        requireAdministrator();
        if (!active && currentUsername.equals(username)) {
            throw new BusinessRuleException("You cannot deactivate your own account.");
        }
        directory.setActive(username, active);
    }

    private String validateName(String original, String username) {
        String name = username == null ? "" : username.strip();
        if (name.isBlank()) {
            throw new IllegalArgumentException("Enter a username.");
        }
        if (!name.equals(original) && directory.findByUsername(name).isPresent()) {
            throw new BusinessRuleException("That username is already taken.");
        }
        return name;
    }

    private Role requireRole(String id) {
        return directory.findRoleById(id).orElseThrow(() -> new IllegalArgumentException("Choose a valid role."));
    }

    private Credentials encodePassword(char[] password) {
        if (password == null || password.length == 0 || java.nio.CharBuffer.wrap(password).chars().allMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("Enter a password.");
        }
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, 256);
        try {
            byte[] hash = SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
            return new Credentials(ALGORITHM, Base64.getEncoder().encodeToString(salt),
                    Base64.getEncoder().encodeToString(hash), ITERATIONS);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Could not prepare the new password.", exception);
        } finally {
            spec.clearPassword();
        }
    }
}
