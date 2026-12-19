package ec.edu.espe.systemliquorstore.view;

import javax.swing.JComboBox;

final class ComboSelection {

    private ComboSelection() {
    }

    static String code(JComboBox<String> combo) {
        Object item = combo.getSelectedItem();
        if (item == null) {
            return null;
        }
        String text = item.toString();
        int separator = text.indexOf(" - ");
        return separator > 0 ? text.substring(0, separator).trim() : text.trim();
    }

    static Integer id(JComboBox<String> combo) {
        String code = code(combo);
        try {
            return code == null ? null : Integer.valueOf(code);
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
