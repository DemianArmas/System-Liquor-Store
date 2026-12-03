package ec.edu.espe.systemliquorstore.view;

import java.awt.Component;
import java.time.LocalDate;
import java.util.Locale;
import javax.swing.JOptionPane;

public final class ViewDialogs {

    private ViewDialogs() {
    }

    public static boolean confirm(Component parent, String message) {
        Object[] options = {"Sí", "No"};
        int choice = JOptionPane.showOptionDialog(
                parent,
                message,
                "Confirmar",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[1]
        );
        return choice == JOptionPane.YES_OPTION;
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Validación", JOptionPane.WARNING_MESSAGE);
    }

    public static String money(double amount) {
        return String.format(Locale.US, "USD %.2f", amount);
    }

    public static String today() {
        return LocalDate.now().toString();
    }
}
