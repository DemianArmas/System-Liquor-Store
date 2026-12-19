package ec.edu.espe.systemliquorstore.model;

import java.util.Locale;

public enum OrderStatus {
    PENDING, RECEIVED;

    public static OrderStatus parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Missing order status.");
        }
        return valueOf(text.trim().toUpperCase(Locale.ROOT));
    }
}
