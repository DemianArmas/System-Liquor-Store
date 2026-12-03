package ec.edu.espe.systemliquorstore.service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;

/** Valida el acceso local de la aplicación, sin consultar MongoDB. */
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

        PBEKeySpec keySpec = new PBEKeySpec(
                password,
                Base64.getDecoder().decode(PASSWORD_SALT),
                ITERATIONS,
                KEY_LENGTH_BITS
        );
        try {
            byte[] candidateHash = SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(keySpec)
                    .getEncoded();
            byte[] expectedHash = Base64.getDecoder().decode(PASSWORD_HASH);
            return MessageDigest.isEqual(expectedHash, candidateHash);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("No se pudo validar el acceso local.", exception);
        } finally {
            keySpec.clearPassword();
        }
    }
}
