package ec.edu.espe.systemliquorstore.view;

import ec.edu.espe.systemliquorstore.controller.SalesHistoryController;
import ec.edu.espe.systemliquorstore.port.Screen;
import ec.edu.espe.systemliquorstore.ui.CompanyIcon;
import ec.edu.espe.systemliquorstore.ui.InputHints;
import ec.edu.espe.systemliquorstore.ui.RecordActions;
import ec.edu.espe.systemliquorstore.ui.SalesHistoryView;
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
import javax.swing.JTextArea;
import javax.swing.JTextField;

public final class SalesHistoryFrame extends JFrame implements Screen {

    private final JTable sales = RecordActions.readOnlyTable("No.", "Date", "Seller", "Payment", "Customer",
            "Disc. %", "Total (USD)", "Profit (USD)");
    private final JTable details = RecordActions.readOnlyTable("Code", "Product", "Quantity", "Unit price", "Amount");

    public SalesHistoryFrame(SalesHistoryController controller) {
        super("Licorería El Gato - Sales history");
        CompanyIcon.apply(this);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTextField date = new JTextField(12);
        JButton search = new JButton("Search");
        JButton clear = new JButton("Show all");
        JButton invoice = new JButton("Generate PDF invoice");
        JButton delete = new JButton("Delete sale");
        JButton back = new JButton("Back to menu");

        JLabel dateLabel = new JLabel("Sale date");
        dateLabel.setLabelFor(date);
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEADING));
        filters.add(dateLabel);
        filters.add(date);
        filters.add(search);
        filters.add(clear);

        JLabel heading = new JLabel("Sales history");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 24f));
        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.add(heading, BorderLayout.NORTH);
        header.add(filters, BorderLayout.SOUTH);

        JTextArea summary = new JTextArea(4, 45);
        summary.setEditable(false);
        summary.setLineWrap(true);
        summary.setWrapStyleWord(true);
        JPanel selectedSale = new JPanel(new BorderLayout(0, 8));
        selectedSale.setBorder(BorderFactory.createTitledBorder("Selected sale details"));
        selectedSale.add(new JScrollPane(summary), BorderLayout.NORTH);
        selectedSale.add(new JScrollPane(details), BorderLayout.CENTER);

        JScrollPane salesList = new JScrollPane(sales);
        salesList.setBorder(BorderFactory.createTitledBorder("Recorded sales"));
        JPanel tables = new JPanel(new GridLayout(2, 1, 0, 10));
        tables.add(salesList);
        tables.add(selectedSale);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        actions.add(invoice);
        actions.add(delete);
        actions.add(back);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        content.add(header, BorderLayout.NORTH);
        content.add(tables, BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);
        setContentPane(content);

        InputHints.describe(search, "Show sales for this date.");
        InputHints.describe(clear, "Clear the date filter.");
        InputHints.describe(invoice, "Generate the invoice for this sale.");
        InputHints.describe(delete, "Delete the sale and restore stock.");

        SalesHistoryView history = new SalesHistoryView(date, sales, details, summary, search, clear, invoice, delete);
        controller.initialize(this, history, null);
        back.addActionListener(event -> controller.returnToMenu());
        getRootPane().setDefaultButton(search);
        setSize(1080, 720);
        setExtendedState(MAXIMIZED_BOTH);
    }
}
