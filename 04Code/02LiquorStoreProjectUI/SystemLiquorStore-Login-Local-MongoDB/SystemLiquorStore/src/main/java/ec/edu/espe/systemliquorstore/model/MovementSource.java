package ec.edu.espe.systemliquorstore.model;

import java.util.Locale;

public enum MovementSource {
    MANUAL, INITIAL, SALE, SALE_REVERSAL, ORDER;

    public static MovementSource parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Missing movement source.");
        }
        return valueOf(text.trim().toUpperCase(Locale.ROOT));
    }
}
