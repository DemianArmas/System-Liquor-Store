package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.view.WelcomeFrame;
import java.util.Arrays;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/** Application entry point and startup coordinator. */
public final class ApplicationController {
    private ApplicationController() { }

    public static void main(String[] args) {
        applySystemLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            ToolTipManager.sharedInstance().setInitialDelay(350);
            String connection = connectionString();
            if (connection == null) return;
            try {
                ApplicationServices services = ApplicationServices.mongoBacked(connection);
                new WelcomeFrame(services).setVisible(true);
            } catch (RuntimeException exception) {
                JOptionPane.showMessageDialog(null,
                        "No se pudo conectar con MongoDB. Revisa la URI y el acceso de red.",
                        "Error de conexión", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static String connectionString() {
        String configured = System.getenv("MONGODB_URI");
        if (configured != null && !configured.isBlank()) return configured.strip();

        JPasswordField field = new JPasswordField(34);
        int choice = JOptionPane.showConfirmDialog(null, new Object[]{"URI de conexión de MongoDB", field},
                "Conexión de Licorería El Gato", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) return null;
        char[] value = field.getPassword();
        try {
            String entered = new String(value).strip();
            return entered.isEmpty() ? null : entered;
        } finally {
            Arrays.fill(value, '\0');
            field.setText("");
        }
    }

    private static void applySystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ignored) {
        }
    }
}
