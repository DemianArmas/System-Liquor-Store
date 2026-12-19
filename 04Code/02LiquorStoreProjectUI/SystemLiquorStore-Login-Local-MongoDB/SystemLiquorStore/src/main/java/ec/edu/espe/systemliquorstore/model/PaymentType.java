package ec.edu.espe.systemliquorstore.model;

import java.util.Locale;

public enum PaymentType {
    CASH, CREDIT;

    public static PaymentType parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Missing payment type.");
        }
        return valueOf(text.trim().toUpperCase(Locale.ROOT));
    }
}
