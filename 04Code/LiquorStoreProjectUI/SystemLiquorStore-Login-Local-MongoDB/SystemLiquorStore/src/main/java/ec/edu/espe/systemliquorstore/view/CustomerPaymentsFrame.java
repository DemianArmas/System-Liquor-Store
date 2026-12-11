package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.controller.CustomerFrameController;
import ec.edu.espe.systemliquorstore.controller.MainMenuController;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public final class CustomerPaymentsFrame extends JFrame {
    private final JTable customers = readOnlyTable("ID", "Nombre", "Cédula", "Saldo pendiente (USD)");
    private final JTable payments = readOnlyTable("Abono", "ID cliente", "Cliente", "Fecha", "Monto (USD)");

    public CustomerPaymentsFrame(ApplicationServices services) {
        super("Licorería El Gato - Registro de abonos");
        CompanyIcon.apply(this);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel heading = new JLabel("Registro de abonos");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 24f));
        JLabel selectedCustomer = new JLabel("Seleccione un cliente de la tabla para registrar un abono.");
        JTextField date = new JTextField(12);
        JTextField amount = new JTextField(10);
        JLabel dateLabel = new JLabel("Fecha del abono");
        JLabel amountLabel = new JLabel("Monto (USD)");
        dateLabel.setLabelFor(date);
        amountLabel.setLabelFor(amount);
        CalendarInput.install(date);
        InputHints.install(amount, "Ej. 12.50", "Ingresa el abono en dólares. Ejemplo 12.50.");
        JButton register = new JButton("Registrar abono");
        JButton back = new JButton("Volver al menú");
        InputHints.describe(register, "Registra el abono para el cliente seleccionado.");

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEADING, 10, 8));
        form.add(dateLabel);
        form.add(date);
        form.add(amountLabel);
        form.add(amount);
        form.add(register);
        JPanel entry = new JPanel(new BorderLayout());
        entry.setBorder(BorderFactory.createTitledBorder("Nuevo abono"));
        entry.add(selectedCustomer, BorderLayout.NORTH);
        entry.add(form, BorderLayout.CENTER);

        JScrollPane customerList = new JScrollPane(customers);
        customerList.setBorder(BorderFactory.createTitledBorder("Clientes y saldos"));
        JScrollPane paymentList = new JScrollPane(payments);
        paymentList.setBorder(BorderFactory.createTitledBorder("Abonos registrados"));
        JPanel lower = new JPanel(new BorderLayout(0, 10));
        lower.add(entry, BorderLayout.NORTH);
        lower.add(paymentList, BorderLayout.CENTER);
        JPanel workspace = new JPanel(new GridLayout(2, 1, 0, 12));
        workspace.add(customerList);
        workspace.add(lower);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        actions.add(back);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        content.add(heading, BorderLayout.NORTH);
        content.add(workspace, BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);
        setContentPane(content);

        TableSorting.install(customers, 0, 3);
        TableSorting.install(payments, 0, 1, 4);
        var controller = new CustomerFrameController(services, this, amount, date, selectedCustomer, customers, payments);
        controller.initialize();
        register.addActionListener(event -> controller.registerPayment());
        back.addActionListener(event -> new MainMenuController(services).returnToMenu(this));
        getRootPane().setDefaultButton(register);
        setSize(1080, 720);
        setExtendedState(MAXIMIZED_BOTH);
    }

    private static JTable readOnlyTable(String... columns) {
        var model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setRowHeight(25);
        return table;
    }
}
