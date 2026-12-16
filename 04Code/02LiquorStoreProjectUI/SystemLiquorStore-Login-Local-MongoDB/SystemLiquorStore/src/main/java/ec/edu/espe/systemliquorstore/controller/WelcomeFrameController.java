package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.view.LoginFrame;
import ec.edu.espe.systemliquorstore.view.WelcomeFrame;
import javax.swing.Timer;

public final class WelcomeFrameController {
    private static final int SPLASH_SECONDS = 4;
    private final ApplicationServices services;
    private Timer timer;
    private int elapsedSeconds;

    public WelcomeFrameController() {
        this(ApplicationServices.inMemory());
    }

    public WelcomeFrameController(ApplicationServices services) {
        this.services = services;
    }

    public void startCountdown(WelcomeFrame view) {
        elapsedSeconds = 0;
        view.showCountdown(0, SPLASH_SECONDS);
        timer = new Timer(1000, event -> {
            elapsedSeconds++;
            int remaining = SPLASH_SECONDS - elapsedSeconds;
            view.showCountdown(elapsedSeconds, Math.max(remaining, 0));
            if (remaining <= 0) {
                navigateToLogin(view);
            }
        });
        timer.start();
    }

    public void navigateToLogin(WelcomeFrame view) {
        if (timer != null) {
            timer.stop();
        }
        new LoginFrame(new LoginController(services)).setVisible(true);
        view.dispose();
    }
}
