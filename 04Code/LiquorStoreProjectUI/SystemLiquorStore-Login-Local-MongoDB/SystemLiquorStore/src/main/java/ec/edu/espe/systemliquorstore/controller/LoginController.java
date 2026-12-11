package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.view.LoginFrame;
import ec.edu.espe.systemliquorstore.view.MainMenuFrame;
import ec.edu.espe.systemliquorstore.view.WelcomeFrame;
import java.util.Arrays;
import java.util.Optional;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Coordinates authentication requests from the login view. */
public final class LoginController {
    private final ApplicationServices services;

    public LoginController(ApplicationServices services) { this.services = services; }

    public LoginController() { this(ApplicationServices.inMemory()); }

    public boolean authenticate(String username, char[] password) {
        return authenticateRole(username, password).isPresent();
    }

    private Optional<String> authenticateRole(String username, char[] password) {
        return services.authentication() == null ? Optional.empty()
                : services.authentication().authenticateRole(username, password);
    }

    public void attemptLogin(LoginFrame view, JTextField usernameField, JPasswordField passwordField) {
        String username = usernameField.getText();
        char[] password = passwordField.getPassword();
        String normalizedUsername = username.trim();
        if (normalizedUsername.isEmpty() || password.length == 0) {
            Arrays.fill(password, '\0');
            JOptionPane.showMessageDialog(view,
                    "Por favor, ingrese su usuario y contraseña.",
                    "Campos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Optional<String> role;
        try {
            role = authenticateRole(normalizedUsername, password);
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(view,
                    "No se pudo validar el acceso. Verifique la conexión con MongoDB.",
                    "Error de acceso", JOptionPane.ERROR_MESSAGE);
            return;
        } finally {
            Arrays.fill(password, '\0');
            passwordField.setText("");
        }

        if (role.isEmpty()) {
            JOptionPane.showMessageDialog(view,
                    "Verifique el usuario, la contraseña y que la cuenta tenga un perfil habilitado.",
                    "Acceso denegado", JOptionPane.ERROR_MESSAGE);
            usernameField.requestFocusInWindow();
            return;
        }

        new MainMenuFrame(services.withRole(role.get())).setVisible(true);
        view.dispose();
    }

    public void returnToWelcome(LoginFrame view) {
        new WelcomeFrame(services).setVisible(true);
        view.dispose();
    }
}
