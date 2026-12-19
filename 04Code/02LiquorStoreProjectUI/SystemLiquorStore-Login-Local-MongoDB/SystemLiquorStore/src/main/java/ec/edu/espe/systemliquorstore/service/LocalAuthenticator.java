package ec.edu.espe.systemliquorstore.service;

import ec.edu.espe.systemliquorstore.model.Role;
import ec.edu.espe.systemliquorstore.model.UserAccount;
import ec.edu.espe.systemliquorstore.persistence.UserRepository;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class LocalAuthenticator {

    private static final int KEY_LENGTH_BITS = 256;

    private LocalAuthenticator() {
    }

    public static boolean passwordMatches(char[] password, String salt, String hash, int iterations) {
        if (password == null || password.length == 0 || salt == null || hash == null || iterations < 100_000) {
            return false;
        }
        PBEKeySpec keySpec = null;
        try {
            keySpec = new PBEKeySpec(password, Base64.getDecoder().decode(salt), iterations, KEY_LENGTH_BITS);
            byte[] candidate = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(keySpec).getEncoded();
            return MessageDigest.isEqual(Base64.getDecoder().decode(hash), candidate);
        } catch (IllegalArgumentException exception) {
            return false;
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Password verification failed.", exception);
        } finally {
            if (keySpec != null) {
                keySpec.clearPassword();
            }
        }
    }

    static Optional<String> authenticateRole(UserRepository users, String username, char[] password) {
        if (users == null || username == null || username.isBlank() || password == null || password.length == 0) {
            return Optional.empty();
        }
        UserAccount account = users.findByUsername(username.trim()).orElse(null);
        if (account == null || !account.active() || account.role() == null || account.credentials() == null) {
            return Optional.empty();
        }
        var credentials = account.credentials();
        if (!"PBKDF2WithHmacSHA256".equals(credentials.algorithm())
                || !passwordMatches(password, credentials.salt(), credentials.hash(), credentials.iterations())) {
            return Optional.empty();
        }
        return users.findRoleById(account.role().id()).filter(role -> role == account.role()).map(Role::id);
    }
}
