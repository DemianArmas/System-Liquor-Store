package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.port.Destination;
import ec.edu.espe.systemliquorstore.port.Navigator;
import ec.edu.espe.systemliquorstore.port.WelcomeView;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import javax.swing.Timer;

public final class WelcomeFrameController extends ScreenController {
    private static final int SPLASH_SECONDS = 4;
    private Timer timer;
    private int elapsedSeconds;

    public WelcomeFrameController() {
        this(ApplicationServices.inMemory());
    }

    public WelcomeFrameController(ApplicationServices services) {
        this(services, ApplicationController.navigator());
    }

    public WelcomeFrameController(ApplicationServices services, Navigator navigator) {
        super(services, navigator);
    }

    public void startCountdown(WelcomeView view) {
        elapsedSeconds = 0;
        updateCountdown(view, SPLASH_SECONDS);
        timer = new Timer(1000, event -> {
            elapsedSeconds++;
            int remaining = SPLASH_SECONDS - elapsedSeconds;
            updateCountdown(view, Math.max(remaining, 0));
            if (remaining <= 0) {
                navigateToLogin(view);
            }
        });
        timer.start();
    }

    public void navigateToLogin(WelcomeView view) {
        if (timer != null) {
            timer.stop();
        }
        navigator.show(view, Destination.LOGIN, services);
    }

    private void updateCountdown(WelcomeView view, int remaining) {
        String unit = remaining == 1 ? " second." : " seconds.";
        view.showCountdown(elapsedSeconds, SPLASH_SECONDS,
                "Sign-in will open automatically in " + remaining + unit);
    }
}
