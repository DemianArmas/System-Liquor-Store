package ec.edu.espe.systemliquorstore.port;

public interface UserView extends Screen {
    void clearAccounts();
    void addAccount(String name, String roleName, String status);
    int selectedRow();
    void showAccount(String name, String roleName, String action);
    String username();
    String role();
    char[] takePassword();
    void clearFields();
    void setRoles(String[] roles);
}
