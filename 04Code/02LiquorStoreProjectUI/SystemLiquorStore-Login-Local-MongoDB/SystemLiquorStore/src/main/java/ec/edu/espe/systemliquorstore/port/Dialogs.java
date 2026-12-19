package ec.edu.espe.systemliquorstore.port;

import ec.edu.espe.systemliquorstore.exception.DataAccessException;

public interface Dialogs {
    record Change(String date, String value, String type) {
    }

    void warn(Screen parent, String message);
    void warn(Screen parent, String message, String title);
    void info(Screen parent, String message);
    void error(Screen parent, String message, String title);
    boolean confirm(Screen parent, String message);
    String chooseExportDirectory(Screen parent);
    Change editPayment(Screen parent, int id, String date, String amount);
    Change editMovement(Screen parent, int id, String code, String date, String quantity, String type);
    void databaseError(Screen parent, DataAccessException exception);

    default void runAction(Screen parent, Runnable action) {
        try {
            action.run();
        } catch (DataAccessException exception) {
            databaseError(parent, exception);
        } catch (NumberFormatException exception) {
            warn(parent, "Enter a valid number.");
        } catch (IllegalStateException | IllegalArgumentException exception) {
            warn(parent, exception.getMessage());
        }
    }
}
