package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.controller.UserController;
import ec.edu.espe.systemliquorstore.port.UserView;
import ec.edu.espe.systemliquorstore.ui.CompanyIcon;
import ec.edu.espe.systemliquorstore.ui.RecordActions;
import ec.edu.espe.systemliquorstore.ui.TableSorting;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public final class UserFrame extends JFrame implements UserView {
    private final JTextField username = new JTextField(16);
    private final JComboBox<String> role = new JComboBox<>();
    private final JPasswordField password = new JPasswordField(16);
    private final JButton toggle = new JButton("Deactivate");
    private final JTable users = RecordActions.readOnlyTable("Username", "Role", "Status");
    private final DefaultTableModel model = (DefaultTableModel) users.getModel();

    public UserFrame(UserController controller) {
        super("Licorería El Gato - User accounts");
        CompanyIcon.apply(this);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEADING, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("User account"));
        form.add(new JLabel("Username"));
        form.add(username);
        form.add(new JLabel("Role"));
        form.add(role);
        form.add(new JLabel("Password"));
        form.add(password);
        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.NORTH);
        top.add(new JLabel("Select a row to edit it. Leave the password blank to keep it unchanged."));
        JButton create = new JButton("Create");
        JButton update = new JButton("Update");
        JButton clear = new JButton("Clear");
        JButton back = new JButton("Back to menu");
        create.addActionListener(event -> controller.save(true));
        update.addActionListener(event -> controller.save(false));
        toggle.addActionListener(event -> controller.changeStatus());
        clear.addActionListener(event -> controller.clear());
        back.addActionListener(event -> controller.returnToMenu());
        JPanel buttons = new JPanel();
        buttons.add(create);
        buttons.add(update);
        buttons.add(toggle);
        buttons.add(clear);
        buttons.add(back);
        TableSorting.singleSelection(users);
        TableSorting.install(users);
        TableSorting.onSelection(users, controller::selectAccount);
        JPanel content = new JPanel(new BorderLayout(10, 12));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        content.add(top, BorderLayout.NORTH);
        content.add(new JScrollPane(users), BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);
        pack();
        setMinimumSize(getPreferredSize());
        controller.initialize(this);
    }

    public void clearAccounts() {
        model.setRowCount(0);
    }

    public void addAccount(String name, String roleName, String status) {
        model.addRow(new Object[]{name, roleName, status});
    }

    public int selectedRow() {
        return TableSorting.selectedModelRow(users);
    }

    public void showAccount(String name, String roleName, String action) {
        username.setText(name);
        role.setSelectedItem(roleName);
        password.setText("");
        toggle.setText(action);
    }

    public String username() {
        return username.getText();
    }

    public String role() {
        return (String) role.getSelectedItem();
    }

    public char[] takePassword() {
        char[] value = password.getPassword();
        password.setText("");
        return value;
    }

    public void clearFields() {
        users.clearSelection();
        username.setText("");
        password.setText("");
        role.setSelectedIndex(0);
        toggle.setText("Deactivate");
    }

    public void setRoles(String[] roles) {
        role.setModel(new DefaultComboBoxModel<>(roles));
    }
}
