package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.port.Destination;
import ec.edu.espe.systemliquorstore.port.Navigator;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.ui.SwingNavigator;
import ec.edu.espe.systemliquorstore.ui.ViewDialogs;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public final class ApplicationController {

    private ApplicationController() {
    }

    public static void main(String[] args) {
        javax.swing.JComponent.setDefaultLocale(java.util.Locale.US);
        applySystemLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            ToolTipManager.sharedInstance().setInitialDelay(350);
            String connection = connectionString();
            if (connection == null) {
                return;
            }
            try {
                ApplicationServices services = ApplicationServices.mongoBacked(connection);
                navigator().show(null, Destination.WELCOME, services);
            } catch (RuntimeException exception) {
                navigator().dialogs().error(null,
                        "Cannot connect to MongoDB. Check the URI and network access.",
                        "Connection error");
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

    static Navigator navigator() {
        return SwingNavigator.INSTANCE;
    }
}
