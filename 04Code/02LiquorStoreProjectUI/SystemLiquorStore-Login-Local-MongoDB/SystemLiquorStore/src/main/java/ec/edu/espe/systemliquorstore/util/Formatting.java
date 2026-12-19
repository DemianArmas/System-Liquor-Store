package ec.edu.espe.systemliquorstore.util;

import java.time.LocalDate;
import java.util.Locale;

public final class Formatting {

    private Formatting() {
    }

    public static String money(double amount) {
        return String.format(Locale.US, "USD %.2f", amount);
    }

    public static String today() {
        return LocalDate.now().toString();
    }

    public static String decimal(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    public static String percentage(double value) {
        return String.format(Locale.US, "%.1f%%", value);
    }
}
