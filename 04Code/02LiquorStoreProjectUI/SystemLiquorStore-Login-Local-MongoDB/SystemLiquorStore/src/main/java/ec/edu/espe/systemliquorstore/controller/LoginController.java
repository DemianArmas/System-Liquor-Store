package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.port.Destination;
import ec.edu.espe.systemliquorstore.port.LoginView;
import ec.edu.espe.systemliquorstore.port.Navigator;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import java.util.Arrays;
import java.util.Optional;

public final class LoginController extends ScreenController {

    public LoginController() {
        this(ApplicationServices.inMemory());
    }

    public LoginController(ApplicationServices services) {
        this(services, ApplicationController.navigator());
    }

    public LoginController(ApplicationServices services, Navigator navigator) {
        super(services, navigator);
    }

    public boolean authenticate(String username, char[] password) {
        return authenticateRole(username, password).isPresent();
    }

    public Optional<String> authenticateRole(String username, char[] password) {
        return services.authenticateRole(username, password);
    }

    public void attemptLogin(LoginView view) {
        String username = view.username();
        char[] password = view.password();
        String normalizedUsername = username.trim();
        if (normalizedUsername.isEmpty() || password.length == 0) {
            Arrays.fill(password, '\0');
            view.clearPassword();
            dialogs.warn(view,
                    "Enter your username and password.",
                    "Missing details");
            return;
        }

        Optional<String> role;
        try {
            role = authenticateRole(normalizedUsername, password);
        } catch (RuntimeException exception) {
            dialogs.error(view,
                    "Could not sign in. Check the MongoDB connection.",
                    "Sign-in error");
            return;
        } finally {
            Arrays.fill(password, '\0');
            view.clearPassword();
        }

        if (role.isEmpty()) {
            dialogs.error(view,
                    "Check the username and password and make sure the account is active.",
                    "Access denied");
            view.focusUsername();
            return;
        }

        navigator.show(view, Destination.MAIN_MENU, services.withAccount(role.get(), normalizedUsername));
    }

    public void returnToWelcome(LoginView view) {
        navigator.show(view, Destination.WELCOME, services);
    }
}
