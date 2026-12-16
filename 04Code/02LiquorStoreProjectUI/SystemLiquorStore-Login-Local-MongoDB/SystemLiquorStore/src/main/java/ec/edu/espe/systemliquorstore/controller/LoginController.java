package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.persistence.UserRepository;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.service.LocalAuthenticator;
import ec.edu.espe.systemliquorstore.ui.ViewDialogs;
import ec.edu.espe.systemliquorstore.view.LoginFrame;
import ec.edu.espe.systemliquorstore.view.MainMenuFrame;
import ec.edu.espe.systemliquorstore.view.WelcomeFrame;
import java.util.Arrays;
import java.util.Optional;
import org.bson.Document;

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

    public Optional<String> authenticateRole(String username, char[] password) {
        UserRepository users = services.users();
        if (users == null || username == null || username.isBlank() || password == null || password.length == 0) {
            return Optional.empty();
        }
        Document account = users.findByUsername(username.trim()).orElse(null);
        if (account == null || !"PBKDF2WithHmacSHA256".equals(account.get("passwordAlgorithm"))
                || !(account.get("iterations") instanceof Number rounds)
                || !(account.get("passwordSalt") instanceof String salt)
                || !(account.get("passwordHash") instanceof String hash)
                || !(account.get("roleId") instanceof String role)
                || !("admin".equals(role) || "seller".equals(role))) {
            return Optional.empty();
        }
        if (!LocalAuthenticator.passwordMatches(password, salt, hash, rounds.intValue())) {
            return Optional.empty();
        }
        return users.findRoleById(role).map(record -> role);
    }

    public void attemptLogin(LoginFrame view) {
        String username = view.username();
        char[] password = view.password();
        String normalizedUsername = username.trim();
        if (normalizedUsername.isEmpty() || password.length == 0) {
            Arrays.fill(password, '\0');
            view.clearPassword();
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
