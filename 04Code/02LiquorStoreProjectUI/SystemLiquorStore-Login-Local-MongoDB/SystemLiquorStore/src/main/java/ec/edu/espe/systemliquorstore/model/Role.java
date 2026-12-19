package ec.edu.espe.systemliquorstore.model;

import java.util.Locale;

public enum Role {
    ADMIN, SELLER;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Role fromId(String id) {
        for (Role role : values()) {
            if (role.id().equals(id)) {
                return role;
            }
        }
        return null;
    }
}
