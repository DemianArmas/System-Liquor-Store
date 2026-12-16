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
import java.util.Optional;
import org.bson.Document;

public final class MongoUserRepository implements UserRepository, AutoCloseable {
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
        users.updateOne(Filters.and(initialUser, Filters.exists("roleId", false),
                Filters.eq("passwordSalt", INITIAL_SALT), Filters.eq("passwordHash", INITIAL_HASH)),
                Updates.set("roleId", "admin"));
    }

    @Override
    public Optional<Document> findByUsername(String username) {
        return Optional.ofNullable(users.find(Filters.eq("username", username)).first());
    }

    @Override
    public Optional<Document> findRoleById(String roleId) {
        return Optional.ofNullable(roles.find(Filters.eq("_id", roleId)).first());
    }

    @Override
    public void close() { client.close(); }
}
