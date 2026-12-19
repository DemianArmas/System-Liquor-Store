package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.model.Role;
import ec.edu.espe.systemliquorstore.port.Navigator;
import ec.edu.espe.systemliquorstore.port.UserView;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.service.UserService;
import ec.edu.espe.systemliquorstore.service.UserService.Account;
import java.util.Arrays;
import java.util.List;

public final class UserController extends ScreenController {
    private final UserService users;
    private UserView view;
    private List<Account> accounts = List.of();

    public UserController(ApplicationServices services) {
        this(services, ApplicationController.navigator());
    }

    public UserController(ApplicationServices services, Navigator navigator) {
        super(services, navigator);
        users = services.userManagement();
    }

    public void initialize(UserView view) {
        this.view = view;
        view.setRoles(new String[]{Role.SELLER.id(), Role.ADMIN.id()});
        refreshAccounts();
    }

    private void refreshAccounts() {
        List<Account> updated = users.listUsers();
        clear();
        view.clearAccounts();
        accounts = updated;
        for (Account account : accounts) {
            view.addAccount(account.username(), account.role(), account.active() ? "Active" : "Inactive");
        }
    }

    private Account selectedAccount() {
        int row = view.selectedRow();
        return row >= 0 && row < accounts.size() ? accounts.get(row) : null;
    }

    public void selectAccount() {
        Account account = selectedAccount();
        if (account != null) {
            view.showAccount(account.username(), account.role(), account.active() ? "Deactivate" : "Activate");
        }
    }

    public void clear() {
        view.clearFields();
    }

    public void save(boolean create) {
        Account selected = selectedAccount();
        String username = view.username().strip();
        if (!create && selected == null) {
            dialogs.warn(view, "Select an account first.");
            return;
        }
        if (!create && !dialogs.confirm(view, "Update account " + selected.username() + "?")) {
            return;
        }
        char[] password = view.takePassword();
        try {
            dialogs.runAction(view, () -> {
                if (create) {
                    users.createUser(username, view.role(), password);
                } else {
                    users.updateUser(selected.username(), username, view.role(), password);
                    if (selected.username().equals(services.username()) && !selected.username().equals(username)) {
                        dialogs.info(view, "Your username changed. Please sign in again.");
                        signOut(view);
                        return;
                    }
                }
                refreshAccounts();
            });
        } finally {
            Arrays.fill(password, (char) 0);
        }
    }

    public void changeStatus() {
        Account selected = selectedAccount();
        if (selected == null) {
            dialogs.warn(view, "Select an account first.");
            return;
        }
        boolean activate = !selected.active();
        if (dialogs.confirm(view, (activate ? "Activate " : "Deactivate ") + selected.username() + "?")) {
            dialogs.runAction(view, () -> {
                users.setActive(selected.username(), activate);
                refreshAccounts();
            });
        }
    }

    public void returnToMenu() {
        returnToMenu(view);
    }
}
