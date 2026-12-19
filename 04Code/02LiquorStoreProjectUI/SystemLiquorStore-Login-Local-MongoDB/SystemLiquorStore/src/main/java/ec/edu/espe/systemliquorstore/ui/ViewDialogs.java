package ec.edu.espe.systemliquorstore.ui;

import ec.edu.espe.systemliquorstore.exception.DataAccessException;
import ec.edu.espe.systemliquorstore.port.Dialogs;
import ec.edu.espe.systemliquorstore.port.Screen;
import java.awt.Component;
import java.io.File;
import java.util.Arrays;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;

public final class ViewDialogs implements Dialogs {

    private Component component(Screen parent) {
        return parent instanceof Component component ? component : null;
    }

    public static String requestConnection() {
        JPasswordField field = new JPasswordField(34);
        int choice = JOptionPane.showConfirmDialog(null, new Object[]{"MongoDB connection URI", field},
                "Licorería El Gato connection", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return null;
        }
        char[] value = field.getPassword();
        try {
            String entered = new String(value).strip();
            return entered.isEmpty() ? null : entered;
        } finally {
            Arrays.fill(value, '\0');
            field.setText("");
        }
    }

    public String chooseExportDirectory(Screen parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setCurrentDirectory(new File("."));
        return chooser.showOpenDialog(component(parent)) == JFileChooser.APPROVE_OPTION
                ? chooser.getSelectedFile().getAbsolutePath() : null;
    }

    public void error(Screen parent, String message, String title) {
        JOptionPane.showMessageDialog(component(parent), message, title, JOptionPane.ERROR_MESSAGE);
    }

    public boolean confirm(Screen parent, String message) {
        Object[] options = {"Yes", "No"};
        int choice = JOptionPane.showOptionDialog(
                component(parent),
                message,
                "Confirm",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[1]
        );
        return choice == JOptionPane.YES_OPTION;
    }

    public void info(Screen parent, String message) {
        JOptionPane.showMessageDialog(component(parent), message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public void warn(Screen parent, String message) {
        warn(parent, message, "Validation");
    }

    public void warn(Screen parent, String message, String title) {
        JOptionPane.showMessageDialog(component(parent), message, title, JOptionPane.WARNING_MESSAGE);
    }

    public void databaseError(Screen parent, DataAccessException exception) {
        error(parent, exception.getMessage(), "Database error");
    }

    public Change editPayment(Screen parent, int id, String date, String amount) {
        return RecordActions.editPayment(component(parent), id, date, amount);
    }

    public Change editMovement(Screen parent, int id, String code, String date, String quantity, String type) {
        return RecordActions.editMovement(component(parent), id, code, date, quantity, type);
    }
}
