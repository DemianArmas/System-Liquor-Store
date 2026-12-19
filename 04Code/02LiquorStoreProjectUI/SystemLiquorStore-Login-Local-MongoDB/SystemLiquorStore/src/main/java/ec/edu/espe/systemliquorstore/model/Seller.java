package ec.edu.espe.systemliquorstore.model;

import java.util.Locale;

public enum Seller {
    OWNER, EMPLOYEE;

    public static Seller parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Missing seller.");
        }
        return valueOf(text.trim().toUpperCase(Locale.ROOT));
    }
}
