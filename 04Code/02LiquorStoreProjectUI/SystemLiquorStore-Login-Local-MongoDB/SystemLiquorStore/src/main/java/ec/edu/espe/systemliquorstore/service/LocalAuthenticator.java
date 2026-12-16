package ec.edu.espe.systemliquorstore.service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class LocalAuthenticator {

    private static final String VALID_USERNAME = "emayala3";
    private static final String PASSWORD_SALT = "3MwVA4MX/MtMcLO9fmsivA==";
    private static final String PASSWORD_HASH = "2EI91cqHlLpHpmRlgAjzmSr/KmP0hpixOhXY6hN2wag=";
    private static final int ITERATIONS = 120_000;
    private static final int KEY_LENGTH_BITS = 256;

    private LocalAuthenticator() {
    }

    public static boolean authenticate(String username, char[] password) {
        if (username == null || password == null
                || !VALID_USERNAME.equals(username.trim())) {
            return false;
        }

        return passwordMatches(password, PASSWORD_SALT, PASSWORD_HASH, ITERATIONS);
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
}
