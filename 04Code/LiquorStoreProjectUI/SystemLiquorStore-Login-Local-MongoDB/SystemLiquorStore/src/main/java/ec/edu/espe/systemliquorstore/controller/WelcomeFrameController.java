package ec.edu.espe.systemliquorstore.controller;

import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import ec.edu.espe.systemliquorstore.view.LoginFrame;
import ec.edu.espe.systemliquorstore.view.WelcomeFrame;
import javax.swing.JLabel;
import javax.swing.JProgressBar;
import javax.swing.ImageIcon;
import javax.swing.Timer;
import java.awt.Image;
import java.net.URL;

/** Coordinates the welcome screen countdown and navigation. */
public final class WelcomeFrameController {
    private static final int SPLASH_SECONDS = 4;
    private final ApplicationServices services;
    private Timer timer;
    private int elapsedSeconds;

    public WelcomeFrameController(ApplicationServices services) { this.services = services; }

    public void loadCompanyLogo(WelcomeFrame view, JLabel logo) {
        URL url=view.getClass().getResource("/images/logo.jpg");
        if(url==null){logo.setText("[Logo Licorería El Gato]");return;}
        logo.setText("");logo.setIcon(new ImageIcon(new ImageIcon(url).getImage().getScaledInstance(220,220,Image.SCALE_SMOOTH)));
    }

    public void startCountdown(WelcomeFrame view, JProgressBar progress, JLabel countdown) {
        elapsedSeconds = 0;
        updateCountdown(progress, countdown, 0, SPLASH_SECONDS);
        timer = new Timer(1000, event -> {
            elapsedSeconds++;
            int remaining = SPLASH_SECONDS - elapsedSeconds;
            updateCountdown(progress, countdown, elapsedSeconds, Math.max(remaining, 0));
            if (remaining <= 0) navigateToLogin(view);
        });
        timer.start();
    }

    private void updateCountdown(JProgressBar progress, JLabel countdown, int elapsed, int remaining) {
        progress.setMinimum(0); progress.setMaximum(SPLASH_SECONDS); progress.setValue(elapsed);
        countdown.setText("El inicio de sesión se abrirá automáticamente en " + remaining
                + (remaining == 1 ? " segundo." : " segundos."));
    }

    public void navigateToLogin(WelcomeFrame view) {
        if (timer != null) timer.stop();
        new LoginFrame(services).setVisible(true);
        view.dispose();
    }
}
