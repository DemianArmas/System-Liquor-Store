package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.view.LoginFrame;
import ec.edu.espe.systemliquorstore.view.MainMenuFrame;
import ec.edu.espe.systemliquorstore.view.ViewDialogs;
import ec.edu.espe.systemliquorstore.view.WelcomeFrame;
import java.util.Arrays;
import java.util.Optional;

public final class LoginController {
    private final ApplicationServices services;

    public LoginController() {
        this(ApplicationServices.inMemory());
    }

    public LoginController(ApplicationServices services) {
        this.services = services;
    }

    public boolean authenticate(String username, char[] password) {
        return authenticateRole(username, password).isPresent();
    }

    private Optional<String> authenticateRole(String username, char[] password) {
        return services.authentication() == null ? Optional.empty()
                : services.authentication().authenticateRole(username, password);
    }

    public void attemptLogin(LoginFrame view) {
        String username = view.username();
        char[] password = view.password();
        String normalizedUsername = username.trim();
        if (normalizedUsername.isEmpty() || password.length == 0) {
            Arrays.fill(password, '\0');
            ViewDialogs.warn(view,
                    "Por favor, ingrese su usuario y contraseña.",
                    "Campos incompletos");
            return;
        }

        Optional<String> role;
        try {
            role = authenticateRole(normalizedUsername, password);
        } catch (RuntimeException exception) {
            ViewDialogs.error(view,
                    "No se pudo validar el acceso. Verifique la conexión con MongoDB.",
                    "Error de acceso");
            return;
        } finally {
            Arrays.fill(password, '\0');
            view.clearPassword();
        }

        if (role.isEmpty()) {
            ViewDialogs.error(view,
                    "Verifique el usuario, la contraseña y que la cuenta tenga un perfil habilitado.",
                    "Acceso denegado");
            view.focusUsername();
            return;
        }

        new MainMenuFrame(new MainMenuController(services.withRole(role.get()))).setVisible(true);
        view.dispose();
    }

    public void returnToWelcome(LoginFrame view) {
        new WelcomeFrame(new WelcomeFrameController(services)).setVisible(true);
        view.dispose();
    }
}
