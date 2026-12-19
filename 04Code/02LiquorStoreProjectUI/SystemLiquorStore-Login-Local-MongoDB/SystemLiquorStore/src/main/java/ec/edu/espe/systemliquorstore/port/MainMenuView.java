package ec.edu.espe.systemliquorstore.port;

public interface MainMenuView extends Screen {
    void setProfileLabel(String text);
    void setAdministrationEnabled(boolean enabled);
    void addCatalogMenuItem(String label, Runnable action, boolean enabled);
    void addOperationMenuItem(String label, Runnable action, boolean enabled);
    void addReportMenuItem(String label, Runnable action, boolean enabled);
}
