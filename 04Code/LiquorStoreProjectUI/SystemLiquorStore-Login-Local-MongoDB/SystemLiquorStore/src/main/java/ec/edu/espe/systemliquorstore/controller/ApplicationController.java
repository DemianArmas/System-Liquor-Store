package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.view.ViewDialogs;
import ec.edu.espe.systemliquorstore.view.WelcomeFrame;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public final class ApplicationController {

    private ApplicationController() {
    }

    public static void main(String[] args) {
        applySystemLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            ToolTipManager.sharedInstance().setInitialDelay(350);
            String connection = connectionString();
            if (connection == null) {
                return;
            }
            try {
                ApplicationServices services = ApplicationServices.mongoBacked(connection);
                new WelcomeFrame(new WelcomeFrameController(services)).setVisible(true);
            } catch (RuntimeException exception) {
                ViewDialogs.error(null,
                        "No se pudo conectar con MongoDB. Revisa la URI y el acceso de red.",
                        "Error de conexión");
            }
        });
    }

    private static String connectionString() {
        String configured = System.getenv("MONGODB_URI");
        if (configured != null && !configured.isBlank()) {
            return configured.strip();
        }

        return ViewDialogs.requestConnection();
    }

    private static void applySystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ignored) {
        }
    }
}
