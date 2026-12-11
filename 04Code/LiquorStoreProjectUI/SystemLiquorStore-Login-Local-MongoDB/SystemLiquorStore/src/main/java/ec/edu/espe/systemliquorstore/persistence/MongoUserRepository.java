package ec.edu.espe.systemliquorstore.persistence;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.bson.Document;

/** Stores salted, one-way password hashes in the users collection. */
public final class MongoUserRepository implements AutoCloseable {
    private static final String INITIAL_USERNAME = "emayala3";
    private static final String INITIAL_SALT = "3MwVA4MX/MtMcLO9fmsivA==";
    private static final String INITIAL_HASH = "2EI91cqHlLpHpmRlgAjzmSr/KmP0hpixOhXY6hN2wag=";
    private static final int ITERATIONS = 120_000;
    private final MongoClient client;
    private final MongoCollection<Document> users;
    private final MongoCollection<Document> roles;

    public MongoUserRepository(String connectionString, String databaseName) {
        if (connectionString == null || connectionString.isBlank()) {
            throw new IllegalArgumentException("Configure la variable de entorno MONGODB_URI.");
        }
        client = MongoClients.create(connectionString);
        MongoDatabase database = client.getDatabase(databaseName);
        users = database.getCollection("users");
        roles = database.getCollection("roles");
        users.createIndex(Indexes.ascending("username"),
                new IndexOptions().unique(true).name("uq_user_username"));
        seedRole("admin", "Administrador");
        seedRole("seller", "Vendedor");
        seedInitialAccount();
    }

    private void seedRole(String id, String name) {
        roles.updateOne(Filters.eq("_id", id), Updates.setOnInsert("name", name),
                new UpdateOptions().upsert(true));
    }

    private void seedInitialAccount() {
        var initialUser = Filters.eq("username", INITIAL_USERNAME);
        users.updateOne(initialUser, Updates.combine(
                Updates.setOnInsert("passwordAlgorithm", "PBKDF2WithHmacSHA256"),
                Updates.setOnInsert("passwordSalt", INITIAL_SALT),
                Updates.setOnInsert("passwordHash", INITIAL_HASH),
                Updates.setOnInsert("iterations", ITERATIONS),
                Updates.setOnInsert("roleId", "admin")), new UpdateOptions().upsert(true));
        // Assign a role only to the original, recognizable bootstrap account.
        users.updateOne(Filters.and(initialUser, Filters.exists("roleId", false),
                Filters.eq("passwordSalt", INITIAL_SALT), Filters.eq("passwordHash", INITIAL_HASH)),
                Updates.set("roleId", "admin"));
    }

    public boolean authenticate(String username, char[] password) {
        return authenticateRole(username, password).isPresent();
    }

    public Optional<String> authenticateRole(String username, char[] password) {
        if (username == null || password == null || password.length == 0) return Optional.empty();
        Document account = users.find(Filters.eq("username", username.trim())).first();
        if (account == null || !passwordMatches(account, password)) return Optional.empty();

        Object roleId = account.get("roleId");
        if (("admin".equals(roleId) || "seller".equals(roleId))
                && roles.find(Filters.eq("_id", roleId)).first() != null) {
            return Optional.of((String) roleId);
        }
        return Optional.empty();
    }

    private boolean passwordMatches(Document account, char[] password) {
        String algorithm = account.getString("passwordAlgorithm");
        String salt = account.getString("passwordSalt");
        String hash = account.getString("passwordHash");
        Number rounds = account.get("iterations", Number.class);
        if (!"PBKDF2WithHmacSHA256".equals(algorithm) || salt == null || hash == null
                || rounds == null || rounds.intValue() < 100_000) return false;
        PBEKeySpec keySpec = null;
        try {
            keySpec = new PBEKeySpec(password, Base64.getDecoder().decode(salt),
                    rounds.intValue(), 256);
            byte[] candidate = SecretKeyFactory.getInstance(algorithm)
                    .generateSecret(keySpec).getEncoded();
            return MessageDigest.isEqual(Base64.getDecoder().decode(hash), candidate);
        } catch (GeneralSecurityException | IllegalArgumentException exception) {
            throw new IllegalStateException("No se pudo validar el acceso de usuario en MongoDB.", exception);
        } finally {
            if (keySpec != null) keySpec.clearPassword();
        }
    }

    @Override
    public void close() { client.close(); }
}
