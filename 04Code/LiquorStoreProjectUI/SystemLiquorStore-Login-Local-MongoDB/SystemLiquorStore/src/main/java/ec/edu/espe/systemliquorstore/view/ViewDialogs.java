package ec.edu.espe.systemliquorstore.view;

import java.awt.Component;
import java.io.File;
import java.util.Arrays;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;

public final class ViewDialogs {

    private ViewDialogs() {
    }

    public static String requestConnection() {
        JPasswordField field = new JPasswordField(34);
        int choice = JOptionPane.showConfirmDialog(null, new Object[]{"URI de conexión de MongoDB", field},
                "Conexión de Licorería El Gato", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return null;
        }
        char[] value = field.getPassword();
        try {
            String entered = new String(value).strip();
            return entered.isEmpty() ? null : entered;
        } finally {
            Arrays.fill(value, '\0');
            field.setText("");
        }
    }

    public static String chooseExportDirectory(Component parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setCurrentDirectory(new File("."));
        return chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION
                ? chooser.getSelectedFile().getAbsolutePath() : null;
    }

    public static void error(Component parent, String message, String title) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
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
        warn(parent, message, "Validación");
    }

    public static void warn(Component parent, String message, String title) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.WARNING_MESSAGE);
    }
}
