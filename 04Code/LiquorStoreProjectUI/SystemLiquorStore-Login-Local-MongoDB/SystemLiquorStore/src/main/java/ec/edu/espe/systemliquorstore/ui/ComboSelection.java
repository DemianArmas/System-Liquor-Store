package ec.edu.espe.systemliquorstore.ui;

import javax.swing.JComboBox;

public final class ComboSelection {

    private ComboSelection() {
    }

    public static String code(JComboBox<String> combo) {
        Object item = combo.getSelectedItem();
        if (item == null) {
            return null;
        }
        String text = item.toString();
        int separator = text.indexOf(" - ");
        return separator > 0 ? text.substring(0, separator).trim() : text.trim();
    }

    public static Integer id(JComboBox<String> combo) {
        String code = code(combo);
        try {
            return code == null ? null : Integer.valueOf(code);
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
