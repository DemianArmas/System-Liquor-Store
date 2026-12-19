package ec.edu.espe.systemliquorstore.model;

import java.util.Locale;

public enum MovementType {
    ENTRY, EXIT;

    public static MovementType parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Missing movement type.");
        }
        return valueOf(text.trim().toUpperCase(Locale.ROOT));
    }
}
