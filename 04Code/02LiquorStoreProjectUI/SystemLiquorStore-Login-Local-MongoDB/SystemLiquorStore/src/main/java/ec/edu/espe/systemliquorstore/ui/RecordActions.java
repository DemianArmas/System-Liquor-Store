package ec.edu.espe.systemliquorstore.ui;

import ec.edu.espe.systemliquorstore.model.MovementType;
import ec.edu.espe.systemliquorstore.port.Dialogs.Change;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public final class RecordActions {
    private RecordActions() {
    }

    public static JButton button(String label, Runnable action) {
        JButton button = new JButton(label);
        button.addActionListener(event -> action.run());
        return button;
    }

    public static void addBar(JFrame frame, JButton... buttons) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEADING, 10, 6));
        for (JButton button : buttons) {
            actions.add(button);
        }
        JPanel content = new JPanel(new BorderLayout());
        content.add(frame.getContentPane(), BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);
        frame.setContentPane(content);
    }

    public static Change editPayment(Component parent, int paymentId, String date, String amount) {
        return edit(parent, "Edit payment #" + paymentId, date, "Amount (USD)", amount, null);
    }

    public static Change editMovement(Component parent, int movementId, String code, String date,
            String quantity, String type) {
        return edit(parent, "Edit movement #" + movementId + " - " + code, date, "Quantity", quantity, type);
    }

    private static Change edit(Component parent, String title, String date, String label, String value, String type) {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        JTextField dateField = new JTextField(date, 13);
        CalendarInput.install(dateField);
        JTextField valueField = new JTextField(value);
        JComboBox<String> types = new JComboBox<>(new String[]{MovementType.ENTRY.name(), MovementType.EXIT.name()});
        if (type != null) {
            types.setSelectedItem(type);
            form.add(new JLabel("Movement type"));
            form.add(types);
        }
        form.add(new JLabel("Date"));
        form.add(dateField);
        form.add(new JLabel(label));
        form.add(valueField);
        int choice = JOptionPane.showConfirmDialog(parent, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return choice == JOptionPane.OK_OPTION
                ? new Change(dateField.getText(), valueField.getText().strip(), (String) types.getSelectedItem())
                : null;
    }

    public static void setColumns(JTable table, String... columns) {
        table.setModel(new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
    }

    public static void showTable(Component parent, String title, List<Object[]> rows, String... columns) {
        JTable table = new JTable();
        setColumns(table, columns);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        rows.forEach(model::addRow);
        table.setPreferredScrollableViewportSize(new Dimension(520, 200));
        JOptionPane.showMessageDialog(parent, new JScrollPane(table), title, JOptionPane.PLAIN_MESSAGE);
    }

    public static JTable readOnlyTable(String... columns) {
        JTable table = new JTable();
        setColumns(table, columns);
        table.setFillsViewportHeight(true);
        table.setRowHeight(25);
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }
}
