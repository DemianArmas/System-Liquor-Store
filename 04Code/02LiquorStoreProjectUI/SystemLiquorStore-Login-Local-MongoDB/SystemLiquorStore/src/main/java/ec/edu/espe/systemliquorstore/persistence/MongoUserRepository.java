package ec.edu.espe.systemliquorstore.persistence;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Updates;
import ec.edu.espe.systemliquorstore.model.Role;
import ec.edu.espe.systemliquorstore.model.UserAccount;
import ec.edu.espe.systemliquorstore.model.UserAccount.Credentials;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.bson.Document;

public final class MongoUserRepository implements UserDirectory {
    private final MongoCollection<Document> users;
    private final MongoCollection<Document> roles;

    public MongoUserRepository(MongoDatabase database) {
        users = database.getCollection("users");
        roles = database.getCollection("roles");
    }

    @Override
    public Optional<UserAccount> findByUsername(String username) {
        return MongoAccess.read(() -> Optional.ofNullable(users.find(Filters.eq("username", username)).first()).map(this::account));
    }

    @Override
    public Optional<Role> findRoleById(String roleId) {
        return MongoAccess.read(() -> {
            Role role = Role.fromId(roleId);
            if (role == null || roles.find(Filters.eq("_id", roleId)).first() == null) {
                return Optional.empty();
            }
            return Optional.of(role);
        });
    }

    @Override
    public List<UserAccount> listAccounts() {
        return MongoAccess.read(() -> {
            return users.find().projection(Projections.include("username", "roleId", "active"))
                    .sort(Indexes.ascending("username")).into(new ArrayList<>()).stream().map(this::account).toList();
        });
    }

    private UserAccount account(Document row) {
        Credentials credentials = null;
        if (row.get("passwordAlgorithm") instanceof String algorithm && row.get("passwordSalt") instanceof String salt
                && row.get("passwordHash") instanceof String hash && row.get("iterations") instanceof Number rounds) {
            credentials = new Credentials(algorithm, salt, hash, rounds.intValue());
        }
        Role role = row.get("roleId") instanceof String id ? Role.fromId(id) : null;
        return new UserAccount(row.getString("username"), role, Boolean.TRUE.equals(row.getOrDefault("active", true)), credentials);
    }

    private Document fields(String username, Role role, Credentials credentials) {
        Document fields = new Document("username", username).append("roleId", role.id());
        if (credentials != null) {
            fields.append("passwordAlgorithm", credentials.algorithm()).append("passwordSalt", credentials.salt())
                    .append("passwordHash", credentials.hash()).append("iterations", credentials.iterations());
        }
        return fields;
    }

    @Override
    public void insertAccount(UserAccount account) {
        MongoAccess.write(() -> {
            users.insertOne(fields(account.username(), account.role(), account.credentials()).append("active", account.active()));
        });
    }

    @Override
    public void updateAccount(String original, String username, Role role, Credentials password) {
        MongoAccess.write(() -> {
            MongoOperationsRepository.requireMatch(users.updateOne(Filters.eq("username", original),
                    new Document("$set", fields(username, role, password))).getMatchedCount());
        });
    }

    @Override
    public void setActive(String username, boolean active) {
        MongoAccess.write(() -> {
            MongoOperationsRepository.requireMatch(users.updateOne(Filters.eq("username", username),
                    Updates.set("active", active)).getMatchedCount());
        });
    }
}
