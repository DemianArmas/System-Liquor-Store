package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.port.Destination;
import ec.edu.espe.systemliquorstore.port.Dialogs;
import ec.edu.espe.systemliquorstore.port.Navigator;
import ec.edu.espe.systemliquorstore.port.Screen;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;

public abstract class ScreenController {
    protected final ApplicationServices services;
    protected final Navigator navigator;
    protected final Dialogs dialogs;

    protected ScreenController(ApplicationServices services, Navigator navigator) {
        this.services = services;
        this.navigator = navigator;
        this.dialogs = navigator.dialogs();
    }

    protected void returnToMenu(Screen current) {
        navigator.show(current, Destination.MAIN_MENU, services);
    }

    protected void signOut(Screen current) {
        navigator.show(current, Destination.LOGIN, services.withRole(null));
    }
}
