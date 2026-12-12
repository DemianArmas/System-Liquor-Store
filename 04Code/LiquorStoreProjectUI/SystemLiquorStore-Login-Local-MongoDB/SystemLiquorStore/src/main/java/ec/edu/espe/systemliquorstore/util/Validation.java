package ec.edu.espe.systemliquorstore.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class Validation {
    private Validation() {
    }
    public static double roundMoney(double value) {
        if (!isFinite(value)) {
            throw new IllegalArgumentException("El resultado numérico no es válido.");
        }
        if (!isFinite(value * 100.0)) {
            throw new IllegalArgumentException("El resultado es demasiado grande.");
        }
        return Math.round(value * 100.0) / 100.0;
    }

    public static boolean isMoney(double value) {
        return isFinite(value) && value == roundMoney(value);
    }

    public static boolean isFinite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }

    public static LocalDate parseDate(String text) {
        if (text == null) {
            return null;
        }
        String value = text.trim();
        if (value.length() != 10) {
            return null;
        }
        try {
            LocalDate date = LocalDate.parse(value);
            return isValidDate(date) ? date : null;
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    public static boolean isValidDate(LocalDate date) {
        return date != null && date.getYear() > 0 && date.getYear() <= 9999;
    }

    public static boolean isText(String text) {
        return text != null && !text.trim().isEmpty();
    }

    public static boolean isValidCedula(String cedula) {
        return cedula != null && cedula.matches("[0-9]{10}");
    }
}

