package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.view.WelcomeFrame;
import javax.swing.JOptionPane;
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
            try {
                ApplicationServices services = ApplicationServices.mongoBacked(System.getenv("MONGODB_URI"));
                new WelcomeFrame(services).setVisible(true);
            } catch (RuntimeException exception) {
                JOptionPane.showMessageDialog(null,
                        "No se pudo conectar con MongoDB Atlas.\n" + exception.getMessage()
                        + "\n\nConfigure MONGODB_URI y verifique el acceso de red en Atlas.",
                        "Error de conexi?n", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static void applySystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ignored) {
        }
    }
}
