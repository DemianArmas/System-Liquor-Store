package ec.edu.espe.systemliquorstore.persistence;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import ec.edu.espe.systemliquorstore.model.Role;
import org.bson.Document;

public final class DatabaseSeeder {
    private static final String INITIAL_USERNAME = "emayala3";
    private static final String INITIAL_SALT = "3MwVA4MX/MtMcLO9fmsivA==";
    private static final String INITIAL_HASH = "2EI91cqHlLpHpmRlgAjzmSr/KmP0hpixOhXY6hN2wag=";
    private static final int ITERATIONS = 120_000;
    private final MongoCollection<Document> users;
    private final MongoCollection<Document> roles;

    public DatabaseSeeder(MongoDatabase database) {
        users = database.getCollection("users");
        roles = database.getCollection("roles");
    }

    public void initialize() {
        users.createIndex(Indexes.ascending("username"),
                new IndexOptions().unique(true).name("uq_user_username"));
        seedRole(Role.ADMIN.id(), "Administrator");
        seedRole(Role.SELLER.id(), "Seller");
        if (users.find().projection(Projections.include("_id")).first() == null) {
            seedInitialAccount();
        } else {
            users.updateOne(Filters.and(Filters.eq("username", INITIAL_USERNAME), Filters.exists("roleId", false),
                    Filters.eq("passwordSalt", INITIAL_SALT), Filters.eq("passwordHash", INITIAL_HASH)),
                    Updates.set("roleId", Role.ADMIN.id()));
        }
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
                Updates.setOnInsert("active", true),
                Updates.setOnInsert("roleId", Role.ADMIN.id())), new UpdateOptions().upsert(true));
    }

}
