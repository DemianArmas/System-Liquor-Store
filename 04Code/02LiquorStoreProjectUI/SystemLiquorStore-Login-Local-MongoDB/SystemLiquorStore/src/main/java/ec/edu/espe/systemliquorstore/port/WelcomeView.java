package ec.edu.espe.systemliquorstore.port;

public interface WelcomeView extends Screen {
    void showCountdown(int elapsed, int duration, String message);
}
