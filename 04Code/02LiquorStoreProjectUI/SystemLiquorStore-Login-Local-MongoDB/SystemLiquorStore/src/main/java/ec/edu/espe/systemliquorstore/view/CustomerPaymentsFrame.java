package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.controller.CustomerPaymentsController;
import ec.edu.espe.systemliquorstore.port.Screen;
import ec.edu.espe.systemliquorstore.ui.CompanyIcon;
import ec.edu.espe.systemliquorstore.ui.CustomerPaymentsView;
import ec.edu.espe.systemliquorstore.ui.InputHints;
import ec.edu.espe.systemliquorstore.ui.RecordActions;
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

public final class CustomerPaymentsFrame extends JFrame implements Screen {

    private final JTable customers = RecordActions.readOnlyTable("ID", "Name", "National ID", "Outstanding balance (USD)");
    private final JTable payments = RecordActions.readOnlyTable("Payment", "Customer ID", "Customer", "Date", "Amount (USD)");

    public CustomerPaymentsFrame(CustomerPaymentsController controller) {
        super("Licorería El Gato - Customer payments");
        CompanyIcon.apply(this);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel heading = new JLabel("Customer payments");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 24f));
        JLabel selectedCustomer = new JLabel("Select a customer from the table to record a payment.");
        JTextField date = new JTextField(12);
        JTextField amount = new JTextField(10);
        JLabel dateLabel = new JLabel("Payment date");
        JLabel amountLabel = new JLabel("Amount (USD)");
        dateLabel.setLabelFor(date);
        amountLabel.setLabelFor(amount);
        JButton register = new JButton("Register payment");
        JButton back = new JButton("Back to menu");
        InputHints.describe(register, "Record a payment for the selected customer.");

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEADING, 10, 8));
        form.add(dateLabel);
        form.add(date);
        form.add(amountLabel);
        form.add(amount);
        form.add(register);
        JPanel entry = new JPanel(new BorderLayout());
        entry.setBorder(BorderFactory.createTitledBorder("New payment"));
        entry.add(selectedCustomer, BorderLayout.NORTH);
        entry.add(form, BorderLayout.CENTER);

        JScrollPane customerList = new JScrollPane(customers);
        customerList.setBorder(BorderFactory.createTitledBorder("Customers and balances"));
        JScrollPane paymentList = new JScrollPane(payments);
        paymentList.setBorder(BorderFactory.createTitledBorder("Recorded payments"));
        JPanel lower = new JPanel(new BorderLayout(0, 10));
        lower.add(entry, BorderLayout.NORTH);
        lower.add(paymentList, BorderLayout.CENTER);
        JPanel workspace = new JPanel(new GridLayout(2, 1, 0, 12));
        workspace.add(customerList);
        workspace.add(lower);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        actions.add(RecordActions.button("Edit payment", controller::editPayment));
        actions.add(RecordActions.button("Delete payment", controller::deletePayment));
        actions.add(back);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        content.add(heading, BorderLayout.NORTH);
        content.add(workspace, BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);
        setContentPane(content);

        CustomerPaymentsView paymentsView = new CustomerPaymentsView(customers, payments, selectedCustomer, amount, date);
        controller.initialize(this, paymentsView, null);
        register.addActionListener(event -> controller.registerPayment());
        back.addActionListener(event -> controller.returnToMenu());
        getRootPane().setDefaultButton(register);
        setSize(1080, 720);
        setExtendedState(MAXIMIZED_BOTH);
    }
}
