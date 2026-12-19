package ec.edu.espe.systemliquorstore.port;

public interface LoginView extends Screen {
    String username();
    char[] password();
    void clearPassword();
    void focusUsername();
}
